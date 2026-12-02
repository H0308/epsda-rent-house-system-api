package org.epsda.common.cache.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.stats.CacheStats;
import org.epsda.common.cache.model.LocalCacheEntry;
import org.epsda.common.redis.service.RedisService;

import java.time.Duration;
import java.util.Collection;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Created with IntelliJ IDEA.
 * Description: 基于 Caffeine（L1）与 Redis（L2）的两级缓存服务接口，支持按条目动态 TTL 与空值占位防穿透
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 16:55
 * Package Name: org.epsda.common.cache.service
 * Project Name: epsda-java-base
 */
public interface TwoLevelCacheService {

    /**
     * L2 Redis 侧存储的空值占位保留标识，用于区分“缓存未命中”与“已缓存的空结果”
     */
    String NULL_VALUE_PLACEHOLDER = "__EPSDA_CACHE_NULL__";

    // ==================== 读取两级缓存 ====================

    /**
     * 读取两级缓存（先查 L1 Caffeine，未命中则查 L2 Redis 并按剩余 TTL 回填 L1）
     *
     * @param key   缓存键
     * @param clazz 目标对象类型
     * @param <T>   目标类型
     * @return 缓存对象，未命中或命中空值占位时返回 {@code null}
     */
    <T> T get(String key, Class<T> clazz);

    /**
     * 读取两级缓存（支持复杂嵌套泛型）
     * <p>注意：针对同一个缓存 Key，业务侧应保持读取与写入的泛型结构一致。</p>
     *
     * @param key           缓存键
     * @param typeReference 目标泛型引用
     * @param <T>           目标类型
     * @return 缓存对象，未命中或命中空值占位时返回 {@code null}
     */
    <T> T get(String key, TypeReference<T> typeReference);

    // ==================== 查询并在未命中时回源加载 ====================

    /**
     * 按 Cache-Aside 模式读取两级缓存，未命中时执行 {@code loader} 回源并自动回写 L2 与 L1
     * <p>L1 过期时间采用模块默认配置且不超过 {@code l2Ttl}；是否缓存空值占位由 {@code epsda.cache.null-value.enabled} 决定。</p>
     *
     * @param key    缓存键
     * @param clazz  目标对象类型
     * @param l2Ttl  二级缓存过期时长（传 {@code null} 表示 L2 持久化不设过期时间）
     * @param loader 回源数据加载器
     * @param <T>    目标类型
     * @return 缓存或回源得到的数据，可能为 {@code null}
     */
    <T> T getOrLoad(String key, Class<T> clazz, Duration l2Ttl, Supplier<T> loader);

    /**
     * 按 Cache-Aside 模式读取两级缓存，支持显式指定 L1 与 L2 过期时长
     *
     * @param key    缓存键
     * @param clazz  目标对象类型
     * @param l1Ttl  一级缓存过期时长（传 {@code null} 时使用默认 L1 TTL）
     * @param l2Ttl  二级缓存过期时长（传 {@code null} 表示 L2 持久化不设过期时间）
     * @param loader 回源数据加载器
     * @param <T>    目标类型
     * @return 缓存或回源得到的数据，可能为 {@code null}
     */
    <T> T getOrLoad(String key, Class<T> clazz, Duration l1Ttl, Duration l2Ttl, Supplier<T> loader);

    /**
     * 按 Cache-Aside 模式读取两级缓存，支持精细控制 L1/L2 TTL 与是否启用空值占位防穿透
     *
     * @param key       缓存键
     * @param clazz     目标对象类型
     * @param l1Ttl     一级缓存过期时长（传 {@code null} 时使用默认 L1 TTL）
     * @param l2Ttl     二级缓存过期时长（传 {@code null} 表示 L2 持久化不设过期时间）
     * @param cacheNull 回源结果为 {@code null} 时是否写入空值占位
     * @param loader    回源数据加载器
     * @param <T>       目标类型
     * @return 缓存或回源得到的数据，可能为 {@code null}
     */
    <T> T getOrLoad(
            String key,
            Class<T> clazz,
            Duration l1Ttl,
            Duration l2Ttl,
            boolean cacheNull,
            Supplier<T> loader);

    /**
     * 按 Cache-Aside 模式读取两级缓存（支持复杂嵌套泛型）
     *
     * @param key           缓存键
     * @param typeReference 目标泛型引用
     * @param l2Ttl         二级缓存过期时长（传 {@code null} 表示 L2 持久化不设过期时间）
     * @param loader        回源数据加载器
     * @param <T>           目标类型
     * @return 缓存或回源得到的数据，可能为 {@code null}
     */
    <T> T getOrLoad(String key, TypeReference<T> typeReference, Duration l2Ttl, Supplier<T> loader);

    /**
     * 按 Cache-Aside 模式读取两级缓存（支持复杂嵌套泛型与显式 L1/L2 TTL）
     *
     * @param key           缓存键
     * @param typeReference 目标泛型引用
     * @param l1Ttl         一级缓存过期时长（传 {@code null} 时使用默认 L1 TTL）
     * @param l2Ttl         二级缓存过期时长（传 {@code null} 表示 L2 持久化不设过期时间）
     * @param loader        回源数据加载器
     * @param <T>           目标类型
     * @return 缓存或回源得到的数据，可能为 {@code null}
     */
    <T> T getOrLoad(
            String key,
            TypeReference<T> typeReference,
            Duration l1Ttl,
            Duration l2Ttl,
            Supplier<T> loader);

    /**
     * 按 Cache-Aside 模式读取两级缓存（支持复杂嵌套泛型、L1/L2 TTL 与空值占位开关）
     *
     * @param key           缓存键
     * @param typeReference 目标泛型引用
     * @param l1Ttl         一级缓存过期时长（传 {@code null} 时使用默认 L1 TTL）
     * @param l2Ttl         二级缓存过期时长（传 {@code null} 表示 L2 持久化不设过期时间）
     * @param cacheNull     回源结果为 {@code null} 时是否写入空值占位
     * @param loader        回源数据加载器
     * @param <T>           目标类型
     * @return 缓存或回源得到的数据，可能为 {@code null}
     */
    <T> T getOrLoad(
            String key,
            TypeReference<T> typeReference,
            Duration l1Ttl,
            Duration l2Ttl,
            boolean cacheNull,
            Supplier<T> loader);

    // ==================== 写入两级缓存 ====================

    /**
     * 写入两级缓存（先写 L2 Redis 再写 L1 Caffeine，L1 取默认 TTL 与 {@code l2Ttl} 的较小值）
     *
     * @param key   缓存键
     * @param value 非空缓存值
     * @param l2Ttl 二级缓存过期时长（传 {@code null} 表示 L2 不设过期时间）
     * @param <T>   值类型
     */
    <T> void put(String key, T value, Duration l2Ttl);

    /**
     * 写入两级缓存并指定 L2 过期时间（兼容时间与单位参数形式）
     *
     * @param key      缓存键
     * @param value    非空缓存值
     * @param timeout  二级缓存过期时间
     * @param timeUnit 时间单位
     * @param <T>      值类型
     */
    <T> void put(String key, T value, long timeout, TimeUnit timeUnit);

    /**
     * 写入两级缓存，支持分别指定 L1 与 L2 的过期时长（L1 实际 TTL 不会超过 L2）
     *
     * @param key   缓存键
     * @param value 非空缓存值
     * @param l1Ttl 一级缓存过期时长（传 {@code null} 时使用默认 L1 TTL）
     * @param l2Ttl 二级缓存过期时长（传 {@code null} 表示 L2 不设过期时间）
     * @param <T>   值类型
     */
    <T> void put(String key, T value, Duration l1Ttl, Duration l2Ttl);

    /**
     * 主动写入空值占位到两级缓存，使用默认空值短 TTL 防止缓存穿透
     *
     * @param key 缓存键
     */
    void putNull(String key);

    /**
     * 主动写入空值占位到两级缓存并指定过期时长
     *
     * @param key     缓存键
     * @param nullTtl 空值占位过期时长
     */
    void putNull(String key, Duration nullTtl);

    // ==================== 仅操作本地一级缓存 ====================

    /**
     * 仅从本地一级缓存读取对象
     *
     * @param key   缓存键
     * @param clazz 目标类型
     * @param <T>   目标类型
     * @return 本地缓存对象，未命中或为空值占位时返回 {@code null}
     */
    <T> T getLocal(String key, Class<T> clazz);

    /**
     * 仅从本地一级缓存读取复杂泛型对象
     *
     * @param key           缓存键
     * @param typeReference 目标泛型引用
     * @param <T>           目标类型
     * @return 本地缓存对象，未命中或为空值占位时返回 {@code null}
     */
    <T> T getLocal(String key, TypeReference<T> typeReference);

    /**
     * 仅写入本地一级缓存（使用默认 L1 TTL）
     *
     * @param key   缓存键
     * @param value 非空缓存值
     * @param <T>   值类型
     */
    <T> void putLocal(String key, T value);

    /**
     * 仅写入本地一级缓存并指定过期时长
     *
     * @param key   缓存键
     * @param value 非空缓存值
     * @param l1Ttl 一级缓存过期时长（传 {@code null} 时使用默认 L1 TTL）
     * @param <T>   值类型
     */
    <T> void putLocal(String key, T value, Duration l1Ttl);

    // ==================== 删除 / 失效缓存 ====================

    /**
     * 同时失效 L2 Redis 与 L1 Caffeine 中的单个缓存条目
     *
     * @param key 缓存键
     */
    void evict(String key);

    /**
     * 批量失效 L2 Redis 与 L1 Caffeine 中的多个缓存条目
     *
     * @param keys 缓存键集合
     */
    void evict(Collection<String> keys);

    /**
     * 仅失效本地一级缓存中的单个条目
     *
     * @param key 缓存键
     */
    void evictLocal(String key);

    /**
     * 仅批量失效本地一级缓存中的多个条目
     *
     * @param keys 缓存键集合
     */
    void evictLocal(Collection<String> keys);

    /**
     * 清空本实例内的全部 Caffeine 本地缓存
     */
    void clearLocal();

    // ==================== 观测与底层访问 ====================

    /**
     * 获取本地一级缓存统计指标（需开启 {@code epsda.cache.local.record-stats=true} 才会计数）
     *
     * @return Caffeine 统计快照
     */
    CacheStats getLocalStats();

    /**
     * 获取底层 Caffeine 本地缓存实例
     *
     * @return Caffeine {@link Cache}
     */
    Cache<String, LocalCacheEntry> getLocalCache();

    /**
     * 获取底层 {@link RedisService}
     *
     * @return {@link RedisService}
     */
    RedisService getRedisService();
}
