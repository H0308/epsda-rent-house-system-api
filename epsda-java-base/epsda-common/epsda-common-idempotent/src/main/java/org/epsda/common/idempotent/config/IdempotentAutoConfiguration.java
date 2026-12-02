package org.epsda.common.idempotent.config;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.annotation.Aspect;
import org.epsda.common.idempotent.aspect.IdempotentAspect;
import org.epsda.common.idempotent.constants.IdempotentConstants;
import org.epsda.common.idempotent.strategy.IdempotentStrategy;
import org.epsda.common.idempotent.strategy.RepeatSubmitStrategy;
import org.epsda.common.idempotent.support.IdempotentActorResolver;
import org.epsda.common.idempotent.support.IdempotentKeyGenerator;
import org.epsda.common.idempotent.support.SaTokenIdempotentActorResolver;
import org.epsda.common.redis.service.RedisService;
import org.epsda.common.security.core.StpKit;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 接口防重复提交与幂等公共模块自动装配配置类（按类路径隔离 Servlet、AOP、Redis 与 Sa-Token）
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 10:00
 * Package Name: org.epsda.common.idempotent.config
 * Project Name: epsda-java-base
 */
@AutoConfiguration(afterName = "org.epsda.common.redis.config.EpsdaRedisAutoConfiguration")
@ConditionalOnProperty(
        prefix = IdempotentConstants.CONFIG_PREFIX,
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
@EnableConfigurationProperties(IdempotentProperties.class)
public class IdempotentAutoConfiguration {

    /**
     * Sa-Token 多账号体系操作人标识解析器自动装配
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(StpKit.class)
    static class SaTokenActorConfiguration {

        @Bean
        @ConditionalOnMissingBean(IdempotentActorResolver.class)
        public IdempotentActorResolver saTokenIdempotentActorResolver() {
            return new SaTokenIdempotentActorResolver();
        }
    }

    /**
     * 基于 Redis 的短时间窗防重复提交策略自动装配
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(RedisService.class)
    static class RedisRepeatSubmitStrategyConfiguration {

        @Bean
        @ConditionalOnMissingBean(RepeatSubmitStrategy.class)
        public RepeatSubmitStrategy repeatSubmitStrategy(
                ObjectProvider<RedisService> redisServiceProvider,
                IdempotentProperties properties) {
            return new RepeatSubmitStrategy(redisServiceProvider, properties);
        }
    }

    /**
     * Servlet Web 环境下的防重切面与 Key 生成器自动装配
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnClass({Aspect.class, HttpServletRequest.class})
    static class ServletIdempotentAspectConfiguration {

        @Bean
        @ConditionalOnMissingBean(IdempotentKeyGenerator.class)
        public IdempotentKeyGenerator idempotentKeyGenerator() {
            return new IdempotentKeyGenerator();
        }

        @Bean
        @ConditionalOnMissingBean(IdempotentAspect.class)
        public IdempotentAspect idempotentAspect(
                ObjectProvider<List<IdempotentStrategy>> strategiesProvider,
                IdempotentKeyGenerator keyGenerator,
                IdempotentProperties properties,
                ObjectProvider<IdempotentActorResolver> actorResolverProvider,
                @Value("${spring.application.name:" + IdempotentConstants.UNKNOWN_SERVICE_NAME + "}") String serviceName) {
            return new IdempotentAspect(
                    strategiesProvider.getIfAvailable(List::of),
                    keyGenerator,
                    properties,
                    actorResolverProvider,
                    serviceName
            );
        }
    }
}
