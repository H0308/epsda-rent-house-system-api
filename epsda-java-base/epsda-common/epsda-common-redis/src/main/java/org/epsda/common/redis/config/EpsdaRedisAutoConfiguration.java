package org.epsda.common.redis.config;

import org.epsda.common.core.utils.JsonUtil;
import org.epsda.common.redis.service.RedisService;
import org.epsda.common.redis.service.RedissonLockService;
import org.epsda.common.redis.service.impl.RedisServiceImpl;
import org.epsda.common.redis.service.impl.RedissonLockServiceImpl;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Created with IntelliJ IDEA.
 * Description: Redis 与分布式锁公共基础自动装配配置类
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 16:50
 * Package Name: org.epsda.common.redis.config
 * Project Name: epsda-java-base
 */
@AutoConfiguration(after = RedisAutoConfiguration.class)
@ConditionalOnClass({RedisTemplate.class, RedisConnectionFactory.class})
@ConditionalOnProperty(prefix = "epsda.redis", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(RedisAutoProperties.class)
public class EpsdaRedisAutoConfiguration {

    /**
     * 注册统一 JSON 序列化的 {@link RedisTemplate}
     * <p>复用全局 {@link JsonUtil#copyObjectMapper()} 的日期格式与空值策略，Key 采用 UTF-8 字符串序列化，
     * Value 采用无 {@code @class} 类型元信息的纯 JSON 序列化，避免跨服务包名耦合。</p>
     *
     * @param redisConnectionFactory Redis 连接工厂
     * @return 配置完成的 {@link RedisTemplate}
     */
    @Bean(name = "epsdaRedisTemplate")
    @Primary
    @ConditionalOnBean(RedisConnectionFactory.class)
    @ConditionalOnMissingBean(name = "epsdaRedisTemplate")
    public RedisTemplate<String, Object> epsdaRedisTemplate(RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(redisConnectionFactory);

        StringRedisSerializer keySerializer = StringRedisSerializer.UTF_8;
        GenericJackson2JsonRedisSerializer valueSerializer =
                new GenericJackson2JsonRedisSerializer(JsonUtil.copyObjectMapper());

        redisTemplate.setKeySerializer(keySerializer);
        redisTemplate.setHashKeySerializer(keySerializer);
        redisTemplate.setValueSerializer(valueSerializer);
        redisTemplate.setHashValueSerializer(valueSerializer);
        redisTemplate.afterPropertiesSet();
        return redisTemplate;
    }

    /**
     * 注册 Redis 通用操作服务
     *
     * @param redisTemplate 统一配置后的 {@link RedisTemplate}
     * @return Redis 操作服务
     */
    @Bean
    @ConditionalOnBean(name = "epsdaRedisTemplate")
    @ConditionalOnMissingBean(RedisService.class)
    public RedisService redisService(
            @Qualifier("epsdaRedisTemplate") RedisTemplate<String, Object> redisTemplate) {
        return new RedisServiceImpl(redisTemplate);
    }

    /**
     * Redisson 分布式锁条件装配，独立隔离 {@link RedissonClient} 类路径依赖
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(RedissonClient.class)
    @ConditionalOnProperty(
            prefix = "epsda.redis",
            name = "lock-enabled",
            havingValue = "true",
            matchIfMissing = true
    )
    static class RedissonLockConfiguration {

        /**
         * 注册基于 Redisson 的分布式锁服务
         *
         * @param redissonClient Redisson 客户端
         * @return 分布式锁服务
         */
        @Bean
        @ConditionalOnBean(RedissonClient.class)
        @ConditionalOnMissingBean(RedissonLockService.class)
        public RedissonLockService redissonLockService(RedissonClient redissonClient) {
            return new RedissonLockServiceImpl(redissonClient);
        }
    }
}
