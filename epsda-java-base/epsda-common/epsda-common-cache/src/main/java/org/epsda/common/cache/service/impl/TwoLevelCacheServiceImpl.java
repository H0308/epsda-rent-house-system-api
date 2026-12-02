package org.epsda.common.cache.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.stats.CacheStats;
import org.epsda.common.cache.config.TwoLevelCacheProperties;
import org.epsda.common.cache.model.LocalCacheEntry;
import org.epsda.common.cache.service.TwoLevelCacheService;
import org.epsda.common.redis.service.RedisService;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.time.Duration;
import java.util.Collection;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Created with IntelliJ IDEA.
 * Description: 基于 Caffeine（L1）与 Redis（L2）的两级缓存服务实现类
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 16:55
 * Package Name: org.epsda.common.cache.service.impl
 * Project Name: epsda-java-base
 */
public class TwoLevelCacheServiceImpl implements TwoLevelCacheService {

    /**
     * 本地默认 TTL 缺失时的安全兜底时长
     */
    private static final Duration FALLBACK_LOCAL_TTL = Duration.ofMinutes(5);

    /**
     * 空值占位默认 TTL 缺失时的安全兜底时长
     */
    private static final Duration FALLBACK_NULL_TTL = Duration.ofSeconds(60);

    /**
     * 转为纳秒时的安全时长上限，避免 {@link Duration#toNanos()} 溢出
     */
    private static final Duration MAX_SAFE_DURATION = Duration.ofDays(365L * 100L);

    private final Cache<String, LocalCacheEntry> localCache;
    private final RedisService redisService;
    private final TwoLevelCacheProperties properties;

    /**
     * 构造两级缓存服务实现
     *
     * @param localCache   Caffeine 一级缓存
     * @param redisService Redis 二级缓存服务
     * @param properties   两级缓存配置属性
     */
    public TwoLevelCacheServiceImpl(
            Cache<String, LocalCacheEntry> localCache,
            RedisService redisService,
            TwoLevelCacheProperties properties) {
        Assert.notNull(localCache, "Local cache must not be null");
        Assert.notNull(redisService, "RedisService must not be null");
        Assert.notNull(properties, "TwoLevelCacheProperties must not be null");
        this.localCache = localCache;
        this.redisService = redisService;
        this.properties = properties;
    }

    // ==================== 读取两级缓存 ====================

    @Override
    public <T> T get(String key, Class<T> clazz) {
        Assert.hasText(key, "Cache key must not be blank");
        Assert.notNull(clazz, "Target class must not be null");
        return getInternal(
                key,
                null,
                value -> convertLocalValue(value, clazz),
                raw -> redisService.convertValue(raw, clazz)
        );
    }

    @Override
    public <T> T get(String key, TypeReference<T> typeReference) {
        Assert.hasText(key, "Cache key must not be blank");
        Assert.notNull(typeReference, "TypeReference must not be null");
        return getInternal(
                key,
                null,
                this::castLocalGenericValue,
                raw -> redisService.convertValue(raw, typeReference)
        );
    }

    // ==================== 查询并在未命中时回源加载 ====================

    @Override
    public <T> T getOrLoad(String key, Class<T> clazz, Duration l2Ttl, Supplier<T> loader) {
        return getOrLoad(key, clazz, null, l2Ttl, properties.getNullValue().isEnabled(), loader);
    }

    @Override
    public <T> T getOrLoad(String key, Class<T> clazz, Duration l1Ttl, Duration l2Ttl, Supplier<T> loader) {
        return getOrLoad(key, clazz, l1Ttl, l2Ttl, properties.getNullValue().isEnabled(), loader);
    }

    @Override
    public <T> T getOrLoad(
            String key,
            Class<T> clazz,
            Duration l1Ttl,
            Duration l2Ttl,
            boolean cacheNull,
            Supplier<T> loader) {
        Assert.hasText(key, "Cache key must not be blank");
        Assert.notNull(clazz, "Target class must not be null");
        Assert.notNull(loader, "Cache loader must not be null");
        return getOrLoadInternal(
                key,
                l1Ttl,
                l2Ttl,
                cacheNull,
                value -> convertLocalValue(value, clazz),
                raw -> redisService.convertValue(raw, clazz),
                loader
        );
    }

    @Override
    public <T> T getOrLoad(String key, TypeReference<T> typeReference, Duration l2Ttl, Supplier<T> loader) {
        return getOrLoad(key, typeReference, null, l2Ttl, properties.getNullValue().isEnabled(), loader);
    }

    @Override
    public <T> T getOrLoad(
            String key,
            TypeReference<T> typeReference,
            Duration l1Ttl,
            Duration l2Ttl,
            Supplier<T> loader) {
        return getOrLoad(key, typeReference, l1Ttl, l2Ttl, properties.getNullValue().isEnabled(), loader);
    }

    @Override
    public <T> T getOrLoad(
            String key,
            TypeReference<T> typeReference,
            Duration l1Ttl,
            Duration l2Ttl,
            boolean cacheNull,
            Supplier<T> loader) {
        Assert.hasText(key, "Cache key must not be blank");
        Assert.notNull(typeReference, "TypeReference must not be null");
        Assert.notNull(loader, "Cache loader must not be null");
        return getOrLoadInternal(
                key,
                l1Ttl,
                l2Ttl,
                cacheNull,
                this::castLocalGenericValue,
                raw -> redisService.convertValue(raw, typeReference),
                loader
        );
    }

    // ==================== 写入两级缓存 ====================

    @Override
    public <T> void put(String key, T value, Duration l2Ttl) {
        put(key, value, null, l2Ttl);
    }

    @Override
    public <T> void put(String key, T value, long timeout, TimeUnit timeUnit) {
        Assert.notNull(timeUnit, "TimeUnit must not be null");
        put(key, value, null, Duration.ofNanos(timeUnit.toNanos(timeout)));
    }

    @Override
    public <T> void put(String key, T value, Duration l1Ttl, Duration l2Ttl) {
        Assert.hasText(key, "Cache key must not be blank");
        Assert.notNull(value, "Cache value must not be null");

        if (l2Ttl != null) {
            Assert.isTrue(!l2Ttl.isZero() && !l2Ttl.isNegative(), "L2 TTL must be positive");
            long l2TtlMillis = Math.max(1L, l2Ttl.toMillis());
            redisService.setCacheObject(key, value, l2TtlMillis, TimeUnit.MILLISECONDS);
        } else {
            redisService.setCacheObject(key, value);
        }

        long localTtlNanos = resolveLocalTtlNanos(l1Ttl, l2Ttl);
        if (localTtlNanos > 0L) {
            localCache.put(key, LocalCacheEntry.of(value, localTtlNanos));
        } else {
            localCache.invalidate(key);
        }
    }

    @Override
    public void putNull(String key) {
        putNull(key, null, resolveNullValueTtl());
    }

    @Override
    public void putNull(String key, Duration nullTtl) {
        putNull(key, null, nullTtl);
    }

    // ==================== 仅操作本地一级缓存 ====================

    @Override
    public <T> T getLocal(String key, Class<T> clazz) {
        Assert.hasText(key, "Cache key must not be blank");
        Assert.notNull(clazz, "Target class must not be null");
        LocalCacheEntry entry = localCache.getIfPresent(key);
        if (entry == null || entry.isEmpty()) {
            return null;
        }
        return convertLocalValue(entry.getValue(), clazz);
    }

    @Override
    public <T> T getLocal(String key, TypeReference<T> typeReference) {
        Assert.hasText(key, "Cache key must not be blank");
        Assert.notNull(typeReference, "TypeReference must not be null");
        LocalCacheEntry entry = localCache.getIfPresent(key);
        if (entry == null || entry.isEmpty()) {
            return null;
        }
        return castLocalGenericValue(entry.getValue());
    }

    @Override
    public <T> void putLocal(String key, T value) {
        putLocal(key, value, null);
    }

    @Override
    public <T> void putLocal(String key, T value, Duration l1Ttl) {
        Assert.hasText(key, "Cache key must not be blank");
        Assert.notNull(value, "Cache value must not be null");
        long localTtlNanos = resolveLocalTtlNanos(l1Ttl, null);
        if (localTtlNanos > 0L) {
            localCache.put(key, LocalCacheEntry.of(value, localTtlNanos));
        }
    }

    // ==================== 删除 / 失效缓存 ====================

    @Override
    public void evict(String key) {
        Assert.hasText(key, "Cache key must not be blank");
        redisService.delete(key);
        localCache.invalidate(key);
    }

    @Override
    public void evict(Collection<String> keys) {
        if (CollectionUtils.isEmpty(keys)) {
            return;
        }
        redisService.delete(keys);
        localCache.invalidateAll(keys);
    }

    @Override
    public void evictLocal(String key) {
        Assert.hasText(key, "Cache key must not be blank");
        localCache.invalidate(key);
    }

    @Override
    public void evictLocal(Collection<String> keys) {
        if (CollectionUtils.isEmpty(keys)) {
            return;
        }
        localCache.invalidateAll(keys);
    }

    @Override
    public void clearLocal() {
        localCache.invalidateAll();
    }

    // ==================== 观测与底层访问 ====================

    @Override
    public CacheStats getLocalStats() {
        return localCache.stats();
    }

    @Override
    public Cache<String, LocalCacheEntry> getLocalCache() {
        return localCache;
    }

    @Override
    public RedisService getRedisService() {
        return redisService;
    }

    // ==================== 内部实现 ====================

    private <T> T getInternal(
            String key,
            Duration l1Ttl,
            Function<Object, T> localConverter,
            Function<Object, T> remoteConverter) {
        LocalCacheEntry localEntry = localCache.getIfPresent(key);
        if (localEntry != null) {
            return localEntry.isEmpty() ? null : localConverter.apply(localEntry.getValue());
        }

        Object raw = redisService.getRawCacheObject(key);
        if (raw == null) {
            return null;
        }

        Duration remainingL2Ttl = resolveRemainingL2Ttl(key);
        if (NULL_VALUE_PLACEHOLDER.equals(raw)) {
            long emptyLocalTtlNanos = resolveLocalTtlNanos(l1Ttl, remainingL2Ttl);
            if (emptyLocalTtlNanos > 0L) {
                localCache.put(key, LocalCacheEntry.empty(emptyLocalTtlNanos));
            }
            return null;
        }

        T value = remoteConverter.apply(raw);
        if (value != null) {
            long localTtlNanos = resolveLocalTtlNanos(l1Ttl, remainingL2Ttl);
            if (localTtlNanos > 0L) {
                localCache.put(key, LocalCacheEntry.of(value, localTtlNanos));
            }
        }
        return value;
    }

    private <T> T getOrLoadInternal(
            String key,
            Duration l1Ttl,
            Duration l2Ttl,
            boolean cacheNull,
            Function<Object, T> localConverter,
            Function<Object, T> remoteConverter,
            Supplier<T> loader) {
        LocalCacheEntry localEntry = localCache.getIfPresent(key);
        if (localEntry != null) {
            if (!localEntry.isEmpty()) {
                return localConverter.apply(localEntry.getValue());
            }
            if (cacheNull) {
                return null;
            }
        }

        Object raw = redisService.getRawCacheObject(key);
        if (raw != null) {
            Duration remainingL2Ttl = resolveRemainingL2Ttl(key);
            if (NULL_VALUE_PLACEHOLDER.equals(raw)) {
                if (cacheNull) {
                    long emptyLocalTtlNanos = resolveLocalTtlNanos(l1Ttl, remainingL2Ttl);
                    if (emptyLocalTtlNanos > 0L) {
                        localCache.put(key, LocalCacheEntry.empty(emptyLocalTtlNanos));
                    }
                    return null;
                }
            } else {
                T value = remoteConverter.apply(raw);
                if (value != null) {
                    long localTtlNanos = resolveLocalTtlNanos(l1Ttl, remainingL2Ttl);
                    if (localTtlNanos > 0L) {
                        localCache.put(key, LocalCacheEntry.of(value, localTtlNanos));
                    }
                    return value;
                }
            }
        }

        T loaded = loader.get();
        if (loaded == null) {
            if (cacheNull) {
                putNull(key, l1Ttl, resolveNullValueTtl());
            }
            return null;
        }

        put(key, loaded, l1Ttl, l2Ttl);
        return loaded;
    }

    private void putNull(String key, Duration l1Ttl, Duration nullTtl) {
        Assert.hasText(key, "Cache key must not be blank");
        if (nullTtl == null || nullTtl.isZero() || nullTtl.isNegative()) {
            return;
        }
        long nullTtlMillis = Math.max(1L, nullTtl.toMillis());
        redisService.setCacheObject(key, NULL_VALUE_PLACEHOLDER, nullTtlMillis, TimeUnit.MILLISECONDS);
        long localTtlNanos = resolveLocalTtlNanos(l1Ttl, nullTtl);
        if (localTtlNanos > 0L) {
            localCache.put(key, LocalCacheEntry.empty(localTtlNanos));
        }
    }

    private Duration resolveRemainingL2Ttl(String key) {
        long remainingMillis = redisService.getExpire(key, TimeUnit.MILLISECONDS);
        if (remainingMillis > 0L) {
            return Duration.ofMillis(remainingMillis);
        }
        if (remainingMillis == -1L) {
            return null;
        }
        return Duration.ZERO;
    }

    private Duration resolveNullValueTtl() {
        Duration configured = properties.getNullValue().getTtl();
        return configured != null ? configured : FALLBACK_NULL_TTL;
    }

    private long resolveLocalTtlNanos(Duration l1Ttl, Duration upperBoundTtl) {
        Duration base = l1Ttl != null ? l1Ttl : properties.getLocal().getDefaultTtl();
        if (base == null) {
            base = FALLBACK_LOCAL_TTL;
        }
        if (base.isZero() || base.isNegative()) {
            return 0L;
        }
        Duration effective = base;
        if (upperBoundTtl != null) {
            if (upperBoundTtl.isZero() || upperBoundTtl.isNegative()) {
                return 0L;
            }
            if (upperBoundTtl.compareTo(effective) < 0) {
                effective = upperBoundTtl;
            }
        }
        if (effective.compareTo(MAX_SAFE_DURATION) > 0) {
            effective = MAX_SAFE_DURATION;
        }
        return effective.toNanos();
    }

    private <T> T convertLocalValue(Object value, Class<T> clazz) {
        if (clazz.isInstance(value)) {
            return clazz.cast(value);
        }
        return redisService.convertValue(value, clazz);
    }

    @SuppressWarnings("unchecked")
    private <T> T castLocalGenericValue(Object value) {
        return (T) value;
    }
}
