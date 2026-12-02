package org.epsda.common.redis.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.epsda.common.core.utils.JsonUtil;
import org.epsda.common.redis.service.RedisService;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Created with IntelliJ IDEA.
 * Description: 基于 RedisTemplate 的通用 Redis 操作服务实现类
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 16:50
 * Package Name: org.epsda.common.redis.service.impl
 * Project Name: epsda-java-base
 */
public class RedisServiceImpl implements RedisService {

    /**
     * 默认 SCAN 单批扫描数量
     */
    private static final long DEFAULT_SCAN_COUNT = 200L;

    /**
     * 默认 SCAN 最大返回键数量上限，避免误扫全库导致内存溢出
     */
    private static final int DEFAULT_SCAN_MAX_SIZE = 10_000;

    /**
     * 原子比较并删除（Compare And Delete）Lua 脚本
     */
    private static final DefaultRedisScript<Long> COMPARE_AND_DELETE_SCRIPT = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end",
            Long.class
    );

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 构造 Redis 操作服务实现
     *
     * @param redisTemplate 统一配置了 JSON 序列化的 {@link RedisTemplate}
     */
    public RedisServiceImpl(RedisTemplate<String, Object> redisTemplate) {
        Assert.notNull(redisTemplate, "RedisTemplate must not be null");
        this.redisTemplate = redisTemplate;
        this.objectMapper = JsonUtil.copyObjectMapper();
    }

    @Override
    public RedisTemplate<String, Object> getRedisTemplate() {
        return redisTemplate;
    }

    // ==================== 通用 Key 操作 ====================

    @Override
    public boolean expire(String key, long timeout, TimeUnit timeUnit) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(timeUnit, "TimeUnit must not be null");
        return redisTemplate.expire(key, timeout, timeUnit);
    }

    @Override
    public long getExpire(String key, TimeUnit timeUnit) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(timeUnit, "TimeUnit must not be null");
        return redisTemplate.getExpire(key, timeUnit);
    }

    @Override
    public boolean hasKey(String key) {
        Assert.hasText(key, "Redis key must not be blank");
        return redisTemplate.hasKey(key);
    }

    @Override
    public void renameKey(String oldKey, String newKey) {
        Assert.hasText(oldKey, "Old key must not be blank");
        Assert.hasText(newKey, "New key must not be blank");
        redisTemplate.rename(oldKey, newKey);
    }

    @Override
    public boolean delete(String key) {
        Assert.hasText(key, "Redis key must not be blank");
        return redisTemplate.delete(key);
    }

    @Override
    public long delete(Collection<String> keys) {
        if (CollectionUtils.isEmpty(keys)) {
            return 0L;
        }
        return redisTemplate.delete(keys);
    }

    @Override
    public Set<String> scanKeys(String pattern) {
        return scanKeys(pattern, DEFAULT_SCAN_COUNT, DEFAULT_SCAN_MAX_SIZE);
    }

    @Override
    public Set<String> scanKeys(String pattern, long count, int maxSize) {
        Assert.hasText(pattern, "Scan pattern must not be blank");
        long resolvedCount = count > 0 ? count : DEFAULT_SCAN_COUNT;
        int resolvedMaxSize = maxSize > 0 ? maxSize : DEFAULT_SCAN_MAX_SIZE;

        ScanOptions scanOptions = ScanOptions.scanOptions()
                .match(pattern)
                .count(resolvedCount)
                .build();

        Set<String> result = redisTemplate.execute((RedisCallback<Set<String>>) connection -> {
            Set<String> matchedKeys = new LinkedHashSet<>();
            try (Cursor<byte[]> cursor = connection.keyCommands().scan(scanOptions)) {
                while (cursor.hasNext() && matchedKeys.size() < resolvedMaxSize) {
                    String key = StringRedisSerializer.UTF_8.deserialize(cursor.next());
                    if (key != null) {
                        matchedKeys.add(key);
                    }
                }
            }
            return matchedKeys;
        });
        return result == null ? Collections.emptySet() : result;
    }

    // ==================== String / Object 操作 ====================

    @Override
    public <T> void setCacheObject(String key, T value) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(value, "Cache value must not be null");
        redisTemplate.opsForValue().set(key, value);
    }

    @Override
    public <T> void setCacheObject(String key, T value, long timeout, TimeUnit timeUnit) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(value, "Cache value must not be null");
        Assert.notNull(timeUnit, "TimeUnit must not be null");
        redisTemplate.opsForValue().set(key, value, timeout, timeUnit);
    }

    @Override
    public <T> boolean setCacheObjectIfAbsent(String key, T value) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(value, "Cache value must not be null");
        return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, value));
    }

    @Override
    public <T> boolean setCacheObjectIfAbsent(String key, T value, long timeout, TimeUnit timeUnit) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(value, "Cache value must not be null");
        Assert.notNull(timeUnit, "TimeUnit must not be null");
        return Boolean.TRUE.equals(redisTemplate.opsForValue().setIfAbsent(key, value, timeout, timeUnit));
    }

    @Override
    public Object getRawCacheObject(String key) {
        Assert.hasText(key, "Redis key must not be blank");
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public <T> T getCacheObject(String key, Class<T> clazz) {
        Assert.notNull(clazz, "Target class must not be null");
        return convertValue(getRawCacheObject(key), clazz);
    }

    @Override
    public <T> T getCacheObject(String key, TypeReference<T> typeReference) {
        Assert.notNull(typeReference, "TypeReference must not be null");
        return convertValue(getRawCacheObject(key), typeReference);
    }

    @Override
    public <T> List<T> getMultiCacheObject(Collection<String> keys, Class<T> clazz) {
        Assert.notNull(clazz, "Target class must not be null");
        if (CollectionUtils.isEmpty(keys)) {
            return Collections.emptyList();
        }
        List<Object> rawList = redisTemplate.opsForValue().multiGet(keys);
        if (CollectionUtils.isEmpty(rawList)) {
            return Collections.emptyList();
        }
        List<T> result = new ArrayList<>(rawList.size());
        for (Object item : rawList) {
            result.add(convertValue(item, clazz));
        }
        return result;
    }

    @Override
    public long increment(String key) {
        return increment(key, 1L);
    }

    @Override
    public long increment(String key, long delta) {
        Assert.hasText(key, "Redis key must not be blank");
        Long value = redisTemplate.opsForValue().increment(key, delta);
        return value == null ? 0L : value;
    }

    @Override
    public long decrement(String key) {
        return decrement(key, 1L);
    }

    @Override
    public long decrement(String key, long delta) {
        Assert.hasText(key, "Redis key must not be blank");
        Long value = redisTemplate.opsForValue().decrement(key, delta);
        return value == null ? 0L : value;
    }

    // ==================== List 操作 ====================

    @Override
    public <T> long setCacheList(String key, List<T> dataList) {
        Assert.hasText(key, "Redis key must not be blank");
        if (CollectionUtils.isEmpty(dataList)) {
            return 0L;
        }
        Long count = redisTemplate.opsForList().rightPushAll(key, new ArrayList<>(dataList));
        return count == null ? 0L : count;
    }

    @Override
    public <T> long leftPushForList(String key, T value) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(value, "List element must not be null");
        Long count = redisTemplate.opsForList().leftPush(key, value);
        return count == null ? 0L : count;
    }

    @Override
    public <T> long rightPushForList(String key, T value) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(value, "List element must not be null");
        Long count = redisTemplate.opsForList().rightPush(key, value);
        return count == null ? 0L : count;
    }

    @Override
    public <T> T leftPopForList(String key, Class<T> clazz) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(clazz, "Target class must not be null");
        return convertValue(redisTemplate.opsForList().leftPop(key), clazz);
    }

    @Override
    public <T> T rightPopForList(String key, Class<T> clazz) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(clazz, "Target class must not be null");
        return convertValue(redisTemplate.opsForList().rightPop(key), clazz);
    }

    @Override
    public <T> long removeFirstFromList(String key, T value) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(value, "List element must not be null");
        Long removed = redisTemplate.opsForList().remove(key, 1L, value);
        return removed == null ? 0L : removed;
    }

    @Override
    public <T> long removeAllFromList(String key, T value) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(value, "List element must not be null");
        Long removed = redisTemplate.opsForList().remove(key, 0L, value);
        return removed == null ? 0L : removed;
    }

    @Override
    public void clearList(String key) {
        Assert.hasText(key, "Redis key must not be blank");
        redisTemplate.delete(key);
    }

    @Override
    public <T> void setListElementAtIndex(String key, long index, T newValue) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(newValue, "New list element must not be null");
        redisTemplate.opsForList().set(key, index, newValue);
    }

    @Override
    public <T> List<T> getCacheList(String key, Class<T> clazz) {
        return getCacheListByRange(key, 0L, -1L, clazz);
    }

    @Override
    public <T> List<T> getCacheList(String key, TypeReference<List<T>> typeReference) {
        return getCacheListByRange(key, 0L, -1L, typeReference);
    }

    @Override
    public <T> List<T> getCacheListByRange(String key, long start, long end, Class<T> clazz) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(clazz, "Element class must not be null");
        List<Object> range = redisTemplate.opsForList().range(key, start, end);
        if (CollectionUtils.isEmpty(range)) {
            return Collections.emptyList();
        }
        JavaType listType = objectMapper.getTypeFactory().constructCollectionType(List.class, clazz);
        return objectMapper.convertValue(range, listType);
    }

    @Override
    public <T> List<T> getCacheListByRange(
            String key,
            long start,
            long end,
            TypeReference<List<T>> typeReference) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(typeReference, "TypeReference must not be null");
        List<Object> range = redisTemplate.opsForList().range(key, start, end);
        if (CollectionUtils.isEmpty(range)) {
            return Collections.emptyList();
        }
        return objectMapper.convertValue(range, typeReference);
    }

    @Override
    public long getCacheListSize(String key) {
        Assert.hasText(key, "Redis key must not be blank");
        Long size = redisTemplate.opsForList().size(key);
        return size == null ? 0L : size;
    }

    // ==================== Set 操作 ====================

    @Override
    public long addSetMembers(String key, Object... members) {
        Assert.hasText(key, "Redis key must not be blank");
        if (members == null || members.length == 0) {
            return 0L;
        }
        Long added = redisTemplate.opsForSet().add(key, members);
        return added == null ? 0L : added;
    }

    @Override
    public long removeSetMembers(String key, Object... members) {
        Assert.hasText(key, "Redis key must not be blank");
        if (members == null || members.length == 0) {
            return 0L;
        }
        Long removed = redisTemplate.opsForSet().remove(key, members);
        return removed == null ? 0L : removed;
    }

    @Override
    public boolean isSetMember(String key, Object member) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(member, "Set member must not be null");
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(key, member));
    }

    @Override
    public <T> Set<T> getCacheSet(String key, Class<T> clazz) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(clazz, "Element class must not be null");
        Set<Object> data = redisTemplate.opsForSet().members(key);
        if (CollectionUtils.isEmpty(data)) {
            return Collections.emptySet();
        }
        JavaType setType = objectMapper.getTypeFactory().constructCollectionType(LinkedHashSet.class, clazz);
        return objectMapper.convertValue(data, setType);
    }

    @Override
    public <T> Set<T> getCacheSet(String key, TypeReference<Set<T>> typeReference) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(typeReference, "TypeReference must not be null");
        Set<Object> data = redisTemplate.opsForSet().members(key);
        if (CollectionUtils.isEmpty(data)) {
            return Collections.emptySet();
        }
        return objectMapper.convertValue(data, typeReference);
    }

    // ==================== ZSet 操作 ====================

    @Override
    public boolean addZSetMember(String key, Object value, double score) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(value, "ZSet member must not be null");
        return Boolean.TRUE.equals(redisTemplate.opsForZSet().add(key, value, score));
    }

    @Override
    public long removeZSetMembers(String key, Object... values) {
        Assert.hasText(key, "Redis key must not be blank");
        if (values == null || values.length == 0) {
            return 0L;
        }
        Long removed = redisTemplate.opsForZSet().remove(key, values);
        return removed == null ? 0L : removed;
    }

    @Override
    public long removeZSetByScore(String key, double minScore, double maxScore) {
        Assert.hasText(key, "Redis key must not be blank");
        Long removed = redisTemplate.opsForZSet().removeRangeByScore(key, minScore, maxScore);
        return removed == null ? 0L : removed;
    }

    @Override
    public <T> Set<T> getCacheZSet(String key, Class<T> clazz) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(clazz, "Element class must not be null");
        Set<Object> data = redisTemplate.opsForZSet().range(key, 0L, -1L);
        if (CollectionUtils.isEmpty(data)) {
            return Collections.emptySet();
        }
        JavaType setType = objectMapper.getTypeFactory().constructCollectionType(LinkedHashSet.class, clazz);
        return objectMapper.convertValue(data, setType);
    }

    @Override
    public <T> Set<T> getCacheZSet(String key, TypeReference<LinkedHashSet<T>> typeReference) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(typeReference, "TypeReference must not be null");
        Set<Object> data = redisTemplate.opsForZSet().range(key, 0L, -1L);
        if (CollectionUtils.isEmpty(data)) {
            return Collections.emptySet();
        }
        return objectMapper.convertValue(data, typeReference);
    }

    @Override
    public <T> Set<T> getCacheZSetDesc(String key, Class<T> clazz) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(clazz, "Element class must not be null");
        Set<Object> data = redisTemplate.opsForZSet().reverseRange(key, 0L, -1L);
        if (CollectionUtils.isEmpty(data)) {
            return Collections.emptySet();
        }
        JavaType setType = objectMapper.getTypeFactory().constructCollectionType(LinkedHashSet.class, clazz);
        return objectMapper.convertValue(data, setType);
    }

    @Override
    public <T> Set<T> getCacheZSetDesc(String key, TypeReference<LinkedHashSet<T>> typeReference) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(typeReference, "TypeReference must not be null");
        Set<Object> data = redisTemplate.opsForZSet().reverseRange(key, 0L, -1L);
        if (CollectionUtils.isEmpty(data)) {
            return Collections.emptySet();
        }
        return objectMapper.convertValue(data, typeReference);
    }

    // ==================== Hash 操作 ====================

    @Override
    public <T> void setCacheMap(String key, Map<String, T> dataMap) {
        Assert.hasText(key, "Redis key must not be blank");
        if (CollectionUtils.isEmpty(dataMap)) {
            return;
        }
        redisTemplate.opsForHash().putAll(key, dataMap);
    }

    @Override
    public <T> void setCacheMapValue(String key, String hashKey, T value) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.hasText(hashKey, "Hash key must not be blank");
        Assert.notNull(value, "Hash value must not be null");
        redisTemplate.opsForHash().put(key, hashKey, value);
    }

    @Override
    public long deleteCacheMapValue(String key, Object... hashKeys) {
        Assert.hasText(key, "Redis key must not be blank");
        if (hashKeys == null || hashKeys.length == 0) {
            return 0L;
        }
        Long deleted = redisTemplate.opsForHash().delete(key, hashKeys);
        return deleted == null ? 0L : deleted;
    }

    @Override
    public <T> Map<String, T> getCacheMap(String key, Class<T> valueClass) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(valueClass, "Value class must not be null");
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);
        if (CollectionUtils.isEmpty(entries)) {
            return Collections.emptyMap();
        }
        JavaType mapType = objectMapper.getTypeFactory()
                .constructMapType(LinkedHashMap.class, String.class, valueClass);
        return objectMapper.convertValue(entries, mapType);
    }

    @Override
    public <T> Map<String, T> getCacheMap(String key, TypeReference<Map<String, T>> typeReference) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(typeReference, "TypeReference must not be null");
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);
        if (CollectionUtils.isEmpty(entries)) {
            return Collections.emptyMap();
        }
        return objectMapper.convertValue(entries, typeReference);
    }

    @Override
    public <T> T getCacheMapValue(String key, String hashKey, Class<T> clazz) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.hasText(hashKey, "Hash key must not be blank");
        Assert.notNull(clazz, "Target class must not be null");
        return convertValue(redisTemplate.opsForHash().get(key, hashKey), clazz);
    }

    @Override
    public <T> T getCacheMapValue(String key, String hashKey, TypeReference<T> typeReference) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.hasText(hashKey, "Hash key must not be blank");
        Assert.notNull(typeReference, "TypeReference must not be null");
        return convertValue(redisTemplate.opsForHash().get(key, hashKey), typeReference);
    }

    @Override
    public <T> List<T> getMultiCacheMapValue(String key, Collection<String> hashKeys, Class<T> clazz) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(clazz, "Target class must not be null");
        if (CollectionUtils.isEmpty(hashKeys)) {
            return Collections.emptyList();
        }
        List<Object> rawList = redisTemplate.opsForHash().multiGet(key, new ArrayList<>(hashKeys));
        if (CollectionUtils.isEmpty(rawList)) {
            return Collections.emptyList();
        }
        List<T> result = new ArrayList<>(rawList.size());
        for (Object item : rawList) {
            result.add(convertValue(item, clazz));
        }
        return result;
    }

    @Override
    public <T> List<T> getMultiCacheMapValue(
            String key,
            Collection<String> hashKeys,
            TypeReference<List<T>> typeReference) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(typeReference, "TypeReference must not be null");
        if (CollectionUtils.isEmpty(hashKeys)) {
            return Collections.emptyList();
        }
        List<Object> rawList = redisTemplate.opsForHash().multiGet(key, new ArrayList<>(hashKeys));
        if (CollectionUtils.isEmpty(rawList)) {
            return Collections.emptyList();
        }
        return objectMapper.convertValue(rawList, typeReference);
    }

    // ==================== Lua 脚本与类型转换 ====================

    @Override
    public boolean compareAndDelete(String key, Object expectedValue) {
        Assert.hasText(key, "Redis key must not be blank");
        Assert.notNull(expectedValue, "Expected value must not be null");
        Long result = redisTemplate.execute(
                COMPARE_AND_DELETE_SCRIPT,
                Collections.singletonList(key),
                expectedValue
        );
        return Long.valueOf(1L).equals(result);
    }

    @Override
    public <T> T executeScript(RedisScript<T> script, List<String> keys, Object... args) {
        Assert.notNull(script, "RedisScript must not be null");
        List<String> resolvedKeys = keys == null ? Collections.emptyList() : keys;
        return redisTemplate.execute(script, resolvedKeys, args);
    }

    @Override
    public <T> T convertValue(Object raw, Class<T> clazz) {
        Assert.notNull(clazz, "Target class must not be null");
        if (raw == null) {
            return null;
        }
        if (clazz.isInstance(raw)) {
            return clazz.cast(raw);
        }
        return objectMapper.convertValue(raw, clazz);
    }

    @Override
    public <T> T convertValue(Object raw, TypeReference<T> typeReference) {
        Assert.notNull(typeReference, "TypeReference must not be null");
        if (raw == null) {
            return null;
        }
        return objectMapper.convertValue(raw, typeReference);
    }
}
