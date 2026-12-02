package org.epsda.common.cache.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Expiry;
import org.epsda.common.cache.model.LocalCacheEntry;
import org.epsda.common.cache.service.TwoLevelCacheService;
import org.epsda.common.cache.service.impl.TwoLevelCacheServiceImpl;
import org.epsda.common.redis.config.EpsdaRedisAutoConfiguration;
import org.epsda.common.redis.service.RedisService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * Created with IntelliJ IDEA.
 * Description: 基于 Caffeine（L1）与 Redis（L2）的两级缓存自动装配配置类
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 16:55
 * Package Name: org.epsda.common.cache.config
 * Project Name: epsda-java-base
 */
@AutoConfiguration(after = EpsdaRedisAutoConfiguration.class)
@ConditionalOnClass({Caffeine.class, RedisService.class})
@ConditionalOnProperty(prefix = "epsda.cache", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(TwoLevelCacheProperties.class)
public class TwoLevelCacheAutoConfiguration {

    /**
     * 注册支持按条目动态过期时间的 Caffeine 本地缓存实例
     *
     * @param properties 两级缓存配置属性
     * @return Caffeine 本地缓存 Bean
     */
    @Bean(name = "epsdaLocalCache")
    @ConditionalOnMissingBean(name = "epsdaLocalCache")
    public Cache<String, LocalCacheEntry> epsdaLocalCache(TwoLevelCacheProperties properties) {
        TwoLevelCacheProperties.LocalProperties local = properties.getLocal();
        int initialCapacity = Math.max(0, local.getInitialCapacity());
        long maximumSize = Math.max(1L, local.getMaximumSize());

        Caffeine<Object, Object> builder = Caffeine.newBuilder()
                .initialCapacity(initialCapacity)
                .maximumSize(maximumSize);
        if (local.isRecordStats()) {
            builder.recordStats();
        }
        return builder.expireAfter(new Expiry<String, LocalCacheEntry>() {
            @Override
            public long expireAfterCreate(String key, LocalCacheEntry value, long currentTime) {
                return Math.max(0L, value.getTtlNanos());
            }

            @Override
            public long expireAfterUpdate(
                    String key,
                    LocalCacheEntry value,
                    long currentTime,
                    long currentDuration) {
                return Math.max(0L, value.getTtlNanos());
            }

            @Override
            public long expireAfterRead(
                    String key,
                    LocalCacheEntry value,
                    long currentTime,
                    long currentDuration) {
                return currentDuration;
            }
        }).build();
    }

    /**
     * 注册两级缓存核心门面服务
     *
     * @param localCache   Caffeine 本地缓存
     * @param redisService Redis 二级缓存服务
     * @param properties   两级缓存配置属性
     * @return 两级缓存服务
     */
    @Bean
    @ConditionalOnBean(RedisService.class)
    @ConditionalOnMissingBean(TwoLevelCacheService.class)
    public TwoLevelCacheService twoLevelCacheService(
            @Qualifier("epsdaLocalCache") Cache<String, LocalCacheEntry> localCache,
            RedisService redisService,
            TwoLevelCacheProperties properties) {
        return new TwoLevelCacheServiceImpl(localCache, redisService, properties);
    }
}
