package org.epsda.auth.service.captcha;

import cloud.tianai.captcha.cache.CacheStore;
import cloud.tianai.captcha.common.AnyMap;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.common.core.utils.JsonUtil;
import org.epsda.common.redis.service.RedisService;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Created with IntelliJ IDEA.
 * Description: 基于项目统一 RedisService 的 tianai-captcha 分布式缓存存储适配器
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 11:35
 * Package Name: org.epsda.auth.service.captcha
 * Project Name: epsda-java-base
 */
@RequiredArgsConstructor
public class RedisCaptchaCacheStore implements CacheStore {

    private final RedisService redisService;

    @Override
    public AnyMap getCache(String key) {
        String json = redisService.getCacheObject(key, String.class);
        return deserialize(json);
    }

    @Override
    public AnyMap getAndRemoveCache(String key) {
        String json = redisService.getCacheObject(key, String.class);
        if (json == null || !redisService.compareAndDelete(key, json)) {
            return null;
        }
        return deserialize(json);
    }

    @Override
    public boolean setCache(String key, AnyMap data, Long expire, TimeUnit timeUnit) {
        if (data == null) {
            return false;
        }
        long resolvedExpire = expire != null && expire > 0L ? expire : AuthConstants.CAPTCHA_CHALLENGE_EXPIRE_SECONDS;
        TimeUnit resolvedUnit = timeUnit != null ? timeUnit : TimeUnit.SECONDS;
        redisService.setCacheObject(key, JsonUtil.toJson(data), resolvedExpire, resolvedUnit);
        return true;
    }

    @Override
    public Long incr(String key, long delta, Long expire, TimeUnit timeUnit) {
        long value = redisService.increment(key, delta);
        if (value == delta && expire != null && expire > 0L && timeUnit != null) {
            redisService.expire(key, expire, timeUnit);
        }
        return value;
    }

    @Override
    public Long getLong(String key) {
        return redisService.getCacheObject(key, Long.class);
    }

    @Override
    public void close() {
        // Redis 连接生命周期由 Spring 容器托管，此处无需额外释放
    }

    private AnyMap deserialize(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        Map<String, Object> map = JsonUtil.fromJsonToMap(json, String.class, Object.class);
        return map == null ? null : AnyMap.of(map);
    }
}
