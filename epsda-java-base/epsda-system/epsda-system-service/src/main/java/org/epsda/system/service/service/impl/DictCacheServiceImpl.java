package org.epsda.system.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.RequiredArgsConstructor;
import org.epsda.common.bizexception.exception.SystemException;
import org.epsda.common.cache.config.TwoLevelCacheProperties;
import org.epsda.common.cache.model.LocalCacheEntry;
import org.epsda.common.cache.service.TwoLevelCacheService;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.redis.service.RedisService;
import org.epsda.system.api.constants.SystemCacheConstants;
import org.epsda.system.api.enums.DictStatus;
import org.epsda.system.api.vo.DictOptionVO;
import org.epsda.system.service.config.SystemDictProperties;
import org.epsda.system.service.converter.DictConverter;
import org.epsda.system.service.entity.DictData;
import org.epsda.system.service.entity.DictType;
import org.epsda.system.service.mapper.DictDataMapper;
import org.epsda.system.service.mapper.DictTypeMapper;
import org.epsda.system.service.service.DictCacheService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Created with IntelliJ IDEA.
 * Description: 基于两级缓存（Caffeine + Redis）的系统字典缓存管理实现
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:30
 * Package Name: org.epsda.system.service.service.impl
 * Project Name: epsda-java-base
 */
@Service
@RequiredArgsConstructor
public class DictCacheServiceImpl implements DictCacheService {

    private static final TypeReference<List<DictOptionVO>> DICT_OPTION_LIST_TYPE = new TypeReference<>() {
    };

    private final TwoLevelCacheService twoLevelCacheService;
    private final TwoLevelCacheProperties twoLevelCacheProperties;
    private final DictTypeMapper dictTypeMapper;
    private final DictDataMapper dictDataMapper;
    private final DictConverter dictConverter;
    private final SystemDictProperties dictProperties;

    @Override
    public List<DictOptionVO> listEnabledOptions(String dictCode) {
        if (!StringUtils.hasText(dictCode)) {
            return Collections.emptyList();
        }
        String normalizedCode = dictCode.trim();
        Duration l1Ttl = Duration.ofSeconds(dictProperties.resolveL1TtlSeconds());
        Duration l2Ttl = resolveL2TtlWithJitter();

        List<DictOptionVO> cached = twoLevelCacheService.getOrLoad(
                buildCacheKey(normalizedCode),
                DICT_OPTION_LIST_TYPE,
                l1Ttl,
                l2Ttl,
                true,
                () -> loadEnabledOptionsFromDb(normalizedCode)
        );
        return cached == null ? Collections.emptyList() : cached;
    }

    @Override
    public Map<String, List<DictOptionVO>> batchListEnabledOptions(Collection<String> dictCodes) {
        if (CollectionUtils.isEmpty(dictCodes)) {
            return Collections.emptyMap();
        }

        List<String> orderedCodes = new ArrayList<>(dictCodes.size());
        Set<String> seen = new LinkedHashSet<>(dictCodes.size());
        for (String code : dictCodes) {
            if (StringUtils.hasText(code)) {
                String trimmed = code.trim();
                if (seen.add(trimmed)) {
                    orderedCodes.add(trimmed);
                }
            }
        }
        if (orderedCodes.isEmpty()) {
            return Collections.emptyMap();
        }

        Duration l1Ttl = Duration.ofSeconds(dictProperties.resolveL1TtlSeconds());
        Map<String, List<DictOptionVO>> resolved = new HashMap<>(orderedCodes.size());
        List<String> l1MissedCodes = new ArrayList<>();

        // 第一层：批量筛查本地 Caffeine 缓存
        Cache<String, LocalCacheEntry> localCache = twoLevelCacheService.getLocalCache();
        for (String code : orderedCodes) {
            LocalCacheEntry entry = localCache.getIfPresent(buildCacheKey(code));
            if (entry == null) {
                l1MissedCodes.add(code);
            } else if (entry.isEmpty()) {
                resolved.put(code, Collections.emptyList());
            } else {
                resolved.put(code, castLocalOptionList(entry.getValue()));
            }
        }

        // 第二层：对 L1 未命中键通过 Redis MGET 一次往返批量拉取
        List<String> l2MissedCodes = new ArrayList<>();
        if (!l1MissedCodes.isEmpty()) {
            RedisService redisService = twoLevelCacheService.getRedisService();
            List<String> l1MissedKeys = l1MissedCodes.stream().map(this::buildCacheKey).toList();
            List<Object> rawValues = redisService.getRedisTemplate().opsForValue().multiGet(l1MissedKeys);
            long nullL1TtlNanos = resolveNullL1TtlNanos(l1Ttl);

            for (int i = 0; i < l1MissedCodes.size(); i++) {
                String code = l1MissedCodes.get(i);
                String key = l1MissedKeys.get(i);
                Object raw = (rawValues != null && i < rawValues.size()) ? rawValues.get(i) : null;
                if (raw == null) {
                    l2MissedCodes.add(code);
                    continue;
                }
                if (TwoLevelCacheService.NULL_VALUE_PLACEHOLDER.equals(raw)) {
                    if (nullL1TtlNanos > 0L) {
                        localCache.put(key, LocalCacheEntry.empty(nullL1TtlNanos));
                    }
                    resolved.put(code, Collections.emptyList());
                    continue;
                }
                List<DictOptionVO> options = redisService.convertValue(raw, DICT_OPTION_LIST_TYPE);
                if (options == null) {
                    l2MissedCodes.add(code);
                    continue;
                }
                List<DictOptionVO> immutableOptions = List.copyOf(options);
                twoLevelCacheService.putLocal(key, immutableOptions, l1Ttl);
                resolved.put(code, immutableOptions);
            }
        }

        // 第三层：对 L2 仍未命中的编码执行固定最多 2 条 SQL 批量回源并回填缓存
        if (!l2MissedCodes.isEmpty()) {
            loadBatchFromDbAndPopulateCache(l2MissedCodes, l1Ttl, resolved);
        }

        // 按调用方原始去重顺序组装最终返回结果
        Map<String, List<DictOptionVO>> orderedResult = new LinkedHashMap<>(orderedCodes.size());
        for (String code : orderedCodes) {
            orderedResult.put(code, resolved.getOrDefault(code, Collections.emptyList()));
        }
        return orderedResult;
    }

    @Override
    public void evictAfterCommit(String dictCode) {
        if (!StringUtils.hasText(dictCode)) {
            return;
        }
        String cacheKey = buildCacheKey(dictCode.trim());
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    twoLevelCacheService.evict(cacheKey);
                }
            });
            return;
        }
        twoLevelCacheService.evict(cacheKey);
    }

    @Override
    public void refreshByCode(String dictCode) {
        if (!StringUtils.hasText(dictCode)) {
            throw new SystemException(ResultCode.DICT_TYPE_NOT_FOUND);
        }
        String normalizedCode = dictCode.trim();
        DictType dictType = dictTypeMapper.selectOne(
                new LambdaQueryWrapper<DictType>()
                        .select(DictType::getId, DictType::getStatus)
                        .eq(DictType::getDictCode, normalizedCode)
        );
        if (dictType == null) {
            throw new SystemException(ResultCode.DICT_TYPE_NOT_FOUND);
        }

        String cacheKey = buildCacheKey(normalizedCode);
        twoLevelCacheService.evict(cacheKey);
        if (Integer.valueOf(DictStatus.ENABLED.getCode()).equals(dictType.getStatus())) {
            List<DictOptionVO> options = loadEnabledOptionsByTypeId(dictType.getId());
            Duration l1Ttl = Duration.ofSeconds(dictProperties.resolveL1TtlSeconds());
            twoLevelCacheService.put(cacheKey, options, l1Ttl, resolveL2TtlWithJitter());
        }
    }

    @Override
    public void refreshAll() {
        Set<String> keysToEvict = new LinkedHashSet<>();
        List<DictType> dictTypes = dictTypeMapper.selectList(
                new LambdaQueryWrapper<DictType>().select(DictType::getDictCode)
        );
        for (DictType dictType : dictTypes) {
            if (StringUtils.hasText(dictType.getDictCode())) {
                keysToEvict.add(buildCacheKey(dictType.getDictCode()));
            }
        }
        // 使用非阻塞 SCAN 扫描所有字典前缀键，一并清理不存在编码或历史编码残留的空值占位
        Set<String> scannedKeys = twoLevelCacheService.getRedisService()
                .scanKeys(SystemCacheConstants.DICT_ITEMS_KEY_PATTERN);
        if (!scannedKeys.isEmpty()) {
            keysToEvict.addAll(scannedKeys);
        }
        if (!keysToEvict.isEmpty()) {
            twoLevelCacheService.evict(keysToEvict);
        }
        // 清理本地缓存中可能存在的防穿透空值占位条目
        twoLevelCacheService.clearLocal();
    }

    private void loadBatchFromDbAndPopulateCache(
            List<String> missedCodes,
            Duration l1Ttl,
            Map<String, List<DictOptionVO>> resolved) {
        List<DictType> enabledTypes = dictTypeMapper.selectList(
                new LambdaQueryWrapper<DictType>()
                        .select(DictType::getId, DictType::getDictCode)
                        .eq(DictType::getStatus, DictStatus.ENABLED.getCode())
                        .in(DictType::getDictCode, missedCodes)
        );

        Map<String, Long> enabledTypeIdByCode = new HashMap<>(enabledTypes.size());
        List<Long> enabledTypeIds = new ArrayList<>(enabledTypes.size());
        for (DictType type : enabledTypes) {
            enabledTypeIdByCode.put(type.getDictCode(), type.getId());
            enabledTypeIds.add(type.getId());
        }

        Map<Long, List<DictOptionVO>> optionsByTypeId = Collections.emptyMap();
        if (!enabledTypeIds.isEmpty()) {
            List<DictData> items = dictDataMapper.selectList(
                    new LambdaQueryWrapper<DictData>()
                            .in(DictData::getDictTypeId, enabledTypeIds)
                            .eq(DictData::getStatus, DictStatus.ENABLED.getCode())
                            .orderByAsc(DictData::getSort, DictData::getId)
            );
            if (!items.isEmpty()) {
                optionsByTypeId = items.stream().collect(Collectors.groupingBy(
                        DictData::getDictTypeId,
                        Collectors.mapping(dictConverter::toDictOptionVO, Collectors.toList())
                ));
            }
        }

        for (String code : missedCodes) {
            String cacheKey = buildCacheKey(code);
            Long typeId = enabledTypeIdByCode.get(code);
            if (typeId == null) {
                twoLevelCacheService.putNull(cacheKey);
                resolved.put(code, Collections.emptyList());
                continue;
            }
            List<DictOptionVO> rawOptions = optionsByTypeId.get(typeId);
            List<DictOptionVO> immutableOptions = CollectionUtils.isEmpty(rawOptions)
                    ? Collections.emptyList()
                    : List.copyOf(rawOptions);
            twoLevelCacheService.put(cacheKey, immutableOptions, l1Ttl, resolveL2TtlWithJitter());
            resolved.put(code, immutableOptions);
        }
    }

    private List<DictOptionVO> loadEnabledOptionsFromDb(String dictCode) {
        DictType dictType = dictTypeMapper.selectOne(
                new LambdaQueryWrapper<DictType>()
                        .select(DictType::getId, DictType::getStatus)
                        .eq(DictType::getDictCode, dictCode)
                        .eq(DictType::getStatus, DictStatus.ENABLED.getCode())
        );
        if (dictType == null) {
            // 返回 null 触发 TwoLevelCacheService 写入短 TTL 空值占位，防止缓存穿透
            return null;
        }
        return loadEnabledOptionsByTypeId(dictType.getId());
    }

    private List<DictOptionVO> loadEnabledOptionsByTypeId(Long dictTypeId) {
        List<DictData> items = dictDataMapper.selectList(
                new LambdaQueryWrapper<DictData>()
                        .eq(DictData::getDictTypeId, dictTypeId)
                        .eq(DictData::getStatus, DictStatus.ENABLED.getCode())
                        .orderByAsc(DictData::getSort, DictData::getId)
        );
        if (items.isEmpty()) {
            return Collections.emptyList();
        }
        return List.copyOf(items.stream().map(dictConverter::toDictOptionVO).toList());
    }

    @SuppressWarnings("unchecked")
    private List<DictOptionVO> castLocalOptionList(Object value) {
        return (List<DictOptionVO>) value;
    }

    private long resolveNullL1TtlNanos(Duration l1Ttl) {
        Duration nullTtl = twoLevelCacheProperties.getNullValue().getTtl();
        if (nullTtl == null || nullTtl.isZero() || nullTtl.isNegative()) {
            return l1Ttl.toNanos();
        }
        Duration effective = nullTtl.compareTo(l1Ttl) < 0 ? nullTtl : l1Ttl;
        return effective.toNanos();
    }

    private Duration resolveL2TtlWithJitter() {
        long baseSeconds = dictProperties.resolveL2TtlSeconds();
        long jitterSeconds = dictProperties.resolveL2TtlJitterSeconds();
        if (jitterSeconds <= 0L) {
            return Duration.ofSeconds(baseSeconds);
        }
        long offset = ThreadLocalRandom.current().nextLong(jitterSeconds + 1L);
        return Duration.ofSeconds(baseSeconds + offset);
    }

    private String buildCacheKey(String dictCode) {
        return SystemCacheConstants.DICT_ITEMS_KEY_PREFIX + dictCode;
    }
}
