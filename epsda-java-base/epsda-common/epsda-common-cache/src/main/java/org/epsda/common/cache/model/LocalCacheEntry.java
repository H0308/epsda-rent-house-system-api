package org.epsda.common.cache.model;

import lombok.Getter;
import org.springframework.util.Assert;

/**
 * Created with IntelliJ IDEA.
 * Description: Caffeine 本地缓存内部条目包装对象，承载按条目独立 TTL 与空值占位标记
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 16:55
 * Package Name: org.epsda.common.cache.model
 * Project Name: epsda-java-base
 */
@Getter
public final class LocalCacheEntry {

    /**
     * 实际缓存值，空值占位条目为 {@code null}
     */
    private final Object value;

    /**
     * 是否为空值占位条目
     */
    private final boolean empty;

    /**
     * 当前条目在本地缓存中的有效时长（纳秒）
     */
    private final long ttlNanos;

    private LocalCacheEntry(Object value, boolean empty, long ttlNanos) {
        this.value = value;
        this.empty = empty;
        this.ttlNanos = Math.max(0L, ttlNanos);
    }

    /**
     * 构造普通非空缓存条目
     *
     * @param value    非空业务数据
     * @param ttlNanos 条目过期时长（纳秒）
     * @return 本地缓存条目
     */
    public static LocalCacheEntry of(Object value, long ttlNanos) {
        Assert.notNull(value, "Local cache value must not be null");
        return new LocalCacheEntry(value, false, ttlNanos);
    }

    /**
     * 构造防穿透空值占位条目
     *
     * @param ttlNanos 空值占位过期时长（纳秒）
     * @return 空值占位条目
     */
    public static LocalCacheEntry empty(long ttlNanos) {
        return new LocalCacheEntry(null, true, ttlNanos);
    }

    @Override
    public String toString() {
        String valueType = value != null ? value.getClass().getSimpleName() : "null";
        return "LocalCacheEntry{empty=" + empty + ", valueType=" + valueType + ", ttlNanos=" + ttlNanos + "}";
    }
}
