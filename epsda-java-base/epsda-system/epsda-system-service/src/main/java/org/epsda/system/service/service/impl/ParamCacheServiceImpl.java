package org.epsda.system.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.benmanes.caffeine.cache.Cache;
import lombok.RequiredArgsConstructor;
import org.epsda.common.bizexception.exception.SystemException;
import org.epsda.common.cache.config.TwoLevelCacheProperties;
import org.epsda.common.cache.model.LocalCacheEntry;
import org.epsda.common.cache.service.TwoLevelCacheService;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.redis.service.RedisService;
import org.epsda.system.api.constants.SystemCacheConstants;
import org.epsda.system.service.config.SystemParamProperties;
import org.epsda.system.service.entity.SysParam;
import org.epsda.system.service.mapper.SysParamMapper;
import org.epsda.system.service.service.ParamCacheService;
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

/**
 * Created with IntelliJ IDEA.
 * Description: 基于两级缓存（Caffeine + Redis）的系统参数缓存读取与失效实现
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 10:00
 * Package Name: org.epsda.system.service.service.impl
 * Project Name: epsda-java-base
 */
@Service
@RequiredArgsConstructor
public class ParamCacheServiceImpl implements ParamCacheService {

    private final TwoLevelCacheService twoLevelCacheService;
    private final TwoLevelCacheProperties twoLevelCacheProperties;
    private final SysParamMapper sysParamMapper;
    private final SystemParamProperties paramProperties;

    @Override
    public String getValue(String paramKey) {
        if (!StringUtils.hasText(paramKey)) {
            return null;
        }
        String normalizedKey = paramKey.trim();
        return twoLevelCacheService.getOrLoad(
                buildCacheKey(normalizedKey),
                String.class,
                Duration.ofSeconds(paramProperties.resolveL1TtlSeconds()),
                resolveL2TtlWithJitter(),
                true,
                () -> loadValueFromDb(normalizedKey)
        );
    }

    @Override
    public Map<String, String> batchGetValues(Collection<String> paramKeys) {
        if (CollectionUtils.isEmpty(paramKeys)) {
            return Collections.emptyMap();
        }

        Set<String> orderedKeys = new LinkedHashSet<>(paramKeys.size());
        for (String key : paramKeys) {
            if (StringUtils.hasText(key)) {
                orderedKeys.add(key.trim());
            }
        }
        if (orderedKeys.isEmpty()) {
            return Collections.emptyMap();
        }
        if (orderedKeys.size() > paramProperties.resolveMaxBatchKeys()) {
            throw new SystemException(ResultCode.PARAM_BATCH_KEY_LIMIT_EXCEEDED);
        }

        Duration l1Ttl = Duration.ofSeconds(paramProperties.resolveL1TtlSeconds());
        Map<String, String> resolved = new HashMap<>(orderedKeys.size());
        List<String> l1MissedKeys = new ArrayList<>();

        // 第一层：批量筛查本地 Caffeine 缓存（空值占位视为参数不存在）
        Cache<String, LocalCacheEntry> localCache = twoLevelCacheService.getLocalCache();
        for (String key : orderedKeys) {
            LocalCacheEntry entry = localCache.getIfPresent(buildCacheKey(key));
            if (entry == null) {
                l1MissedKeys.add(key);
            } else if (!entry.isEmpty() && entry.getValue() instanceof String value) {
                resolved.put(key, value);
            }
        }

        // 第二层：对 L1 未命中键通过 Redis MGET 一次往返批量拉取
        List<String> l2MissedKeys = new ArrayList<>();
        if (!l1MissedKeys.isEmpty()) {
            RedisService redisService = twoLevelCacheService.getRedisService();
            List<String> l1MissedCacheKeys = l1MissedKeys.stream().map(this::buildCacheKey).toList();
            List<Object> rawValues = redisService.getRedisTemplate().opsForValue().multiGet(l1MissedCacheKeys);
            long nullL1TtlNanos = resolveNullL1TtlNanos(l1Ttl);

            for (int i = 0; i < l1MissedKeys.size(); i++) {
                String key = l1MissedKeys.get(i);
                String cacheKey = l1MissedCacheKeys.get(i);
                Object raw = (rawValues != null && i < rawValues.size()) ? rawValues.get(i) : null;
                if (raw == null) {
                    l2MissedKeys.add(key);
                    continue;
                }
                if (TwoLevelCacheService.NULL_VALUE_PLACEHOLDER.equals(raw)) {
                    if (nullL1TtlNanos > 0L) {
                        localCache.put(cacheKey, LocalCacheEntry.empty(nullL1TtlNanos));
                    }
                    continue;
                }
                String value = redisService.convertValue(raw, String.class);
                if (value == null) {
                    l2MissedKeys.add(key);
                    continue;
                }
                twoLevelCacheService.putLocal(cacheKey, value, l1Ttl);
                resolved.put(key, value);
            }
        }

        // 第三层：对 L2 仍未命中的参数键执行一条 IN 查询批量回源并回填缓存
        if (!l2MissedKeys.isEmpty()) {
            loadBatchFromDbAndPopulateCache(l2MissedKeys, l1Ttl, resolved);
        }

        // 按调用方原始去重顺序组装结果，不存在的参数键不放入映射
        Map<String, String> orderedResult = new LinkedHashMap<>(orderedKeys.size());
        for (String key : orderedKeys) {
            String value = resolved.get(key);
            if (value != null) {
                orderedResult.put(key, value);
            }
        }
        return orderedResult;
    }

    @Override
    public void evictAfterCommit(String paramKey) {
        if (!StringUtils.hasText(paramKey)) {
            return;
        }
        String cacheKey = buildCacheKey(paramKey.trim());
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

    private void loadBatchFromDbAndPopulateCache(List<String> missedKeys, Duration l1Ttl, Map<String, String> resolved) {
        List<SysParam> params = sysParamMapper.selectList(
                new LambdaQueryWrapper<SysParam>()
                        .select(SysParam::getParamKey, SysParam::getParamValue)
                        .in(SysParam::getParamKey, missedKeys)
        );
        Map<String, String> valueByKey = new HashMap<>(params.size());
        for (SysParam param : params) {
            valueByKey.put(param.getParamKey(), param.getParamValue());
        }

        for (String key : missedKeys) {
            String cacheKey = buildCacheKey(key);
            String value = valueByKey.get(key);
            if (value == null) {
                twoLevelCacheService.putNull(cacheKey);
                continue;
            }
            twoLevelCacheService.put(cacheKey, value, l1Ttl, resolveL2TtlWithJitter());
            resolved.put(key, value);
        }
    }

    private String loadValueFromDb(String paramKey) {
        SysParam param = sysParamMapper.selectOne(
                new LambdaQueryWrapper<SysParam>()
                        .select(SysParam::getParamValue)
                        .eq(SysParam::getParamKey, paramKey)
        );
        // 返回 null 触发 TwoLevelCacheService 写入短 TTL 空值占位，防止缓存穿透
        return param == null ? null : param.getParamValue();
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
        long baseSeconds = paramProperties.resolveL2TtlSeconds();
        long jitterSeconds = paramProperties.resolveL2TtlJitterSeconds();
        if (jitterSeconds <= 0L) {
            return Duration.ofSeconds(baseSeconds);
        }
        long offset = ThreadLocalRandom.current().nextLong(jitterSeconds + 1L);
        return Duration.ofSeconds(baseSeconds + offset);
    }

    private String buildCacheKey(String paramKey) {
        return SystemCacheConstants.PARAM_VALUE_KEY_PREFIX + paramKey;
    }
}
