package org.epsda.common.security.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpInterface;
import cn.dev33.satoken.strategy.SaAnnotationStrategy;
import org.epsda.common.domain.constants.GatewayConstants;
import org.epsda.common.mybatisplus.handler.CurrentAuditorProvider;
import org.epsda.common.redis.service.RedisService;
import org.epsda.common.security.constants.SecurityConstants;
import org.epsda.common.security.core.StpKit;
import org.epsda.common.security.filter.GatewayHmacVerifyFilter;
import org.epsda.common.security.filter.NonceReplayChecker;
import org.epsda.common.security.permission.PermissionFallbackLoader;
import org.epsda.common.security.permission.RedisStpInterfaceImpl;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.concurrent.TimeUnit;

/**
 * Created with IntelliJ IDEA.
 * Description: 公共安全鉴权自动装配配置类（兼容 Servlet 微服务与 WebFlux 网关）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:52
 * Package Name: org.epsda.common.security.config
 * Project Name: epsda-java-base
 */
@AutoConfiguration
public class SecurityAutoConfiguration {

    /**
     * 启动时统一注册多账号 JWT Simple 认证逻辑，并开启基于 Spring 的组合注解合并解析能力
     *
     * @return 初始化回调
     */
    @Bean
    public SmartInitializingSingleton epsdaSaTokenInitializer() {
        return () -> {
            StpKit.registerAll();
            SaAnnotationStrategy.instance.getAnnotation = AnnotatedElementUtils::getMergedAnnotation;
        };
    }

    /**
     * Servlet Web 环境下的注解鉴权拦截器与下游网关 HMAC 验签配置
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnClass({WebMvcConfigurer.class, SaInterceptor.class})
    @EnableConfigurationProperties(GatewayHmacVerifyProperties.class)
    static class ServletSecurityConfiguration {

        @Bean
        public WebMvcConfigurer epsdaSaTokenWebMvcConfigurer() {
            return new WebMvcConfigurer() {
                @Override
                public void addInterceptors(InterceptorRegistry registry) {
                    // 仅启用注解鉴权，细粒度权限由业务方法上的组合注解控制
                    registry.addInterceptor(new SaInterceptor())
                            .addPathPatterns(SecurityConstants.API_ALL_PATTERN);
                }
            };
        }

        @Bean
        @ConditionalOnMissingBean(name = "gatewayHmacVerifyFilterRegistration")
        public FilterRegistrationBean<GatewayHmacVerifyFilter> gatewayHmacVerifyFilterRegistration(
                GatewayHmacVerifyProperties properties,
                ObjectProvider<NonceReplayChecker> nonceReplayCheckerProvider) {
            FilterRegistrationBean<GatewayHmacVerifyFilter> registration = new FilterRegistrationBean<>();
            registration.setFilter(new GatewayHmacVerifyFilter(properties, nonceReplayCheckerProvider.getIfAvailable()));
            registration.addUrlPatterns(SecurityConstants.API_PATH_PREFIX + "/*");
            registration.setOrder(SecurityConstants.GATEWAY_HMAC_FILTER_ORDER);
            return registration;
        }
    }

    /**
     * 基于共享 Redis 缓存的 RBAC 权限读取与网关 Nonce 防重放自动装配
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(RedisService.class)
    static class RedisSecurityConfiguration {

        @Bean
        @ConditionalOnBean(RedisService.class)
        @ConditionalOnMissingBean(StpInterface.class)
        public StpInterface redisStpInterface(
                RedisService redisService,
                ObjectProvider<PermissionFallbackLoader> fallbackLoaderProvider) {
            return new RedisStpInterfaceImpl(redisService, fallbackLoaderProvider.getIfAvailable());
        }

        @Bean
        @ConditionalOnBean(RedisService.class)
        @ConditionalOnMissingBean(NonceReplayChecker.class)
        public NonceReplayChecker redisNonceReplayChecker(RedisService redisService) {
            return (nonce, expireMillis) -> redisService.setCacheObjectIfAbsent(
                    GatewayConstants.HMAC_NONCE_KEY_PREFIX + nonce,
                    SecurityConstants.NONCE_MARKER_VALUE,
                    expireMillis,
                    TimeUnit.MILLISECONDS
            );
        }
    }

    /**
     * MyBatis Plus 审计操作人提供器自动装配，支持多账号体系自动识别当前登录人
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(CurrentAuditorProvider.class)
    static class AuditorProviderConfiguration {

        @Bean
        @ConditionalOnMissingBean(CurrentAuditorProvider.class)
        public CurrentAuditorProvider multiAccountAuditorProvider() {
            return StpKit::getCurrentLoginIdOrNull;
        }
    }
}
