package org.epsda.common.operlog.config;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.annotation.Aspect;
import org.epsda.common.core.config.ThreadPoolAutoConfiguration;
import org.epsda.common.operlog.aspect.OperLogAspect;
import org.epsda.common.operlog.constants.OperLogConstants;
import org.epsda.common.operlog.publisher.OperLogPublisher;
import org.epsda.common.operlog.publisher.RabbitOperLogPublisher;
import org.epsda.common.operlog.support.OperLogSanitizer;
import org.epsda.common.operlog.support.OperatorContextResolver;
import org.epsda.common.operlog.support.SaTokenOperatorContextResolver;
import org.epsda.common.rabbitmq.config.RabbitMqAutoConfiguration;
import org.epsda.common.rabbitmq.sender.RabbitMessageSender;
import org.epsda.common.security.core.StpKit;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.util.Assert;

/**
 * Created with IntelliJ IDEA.
 * Description: 操作日志采集模块自动装配配置类（按类路径隔离 Servlet、AOP、RabbitMQ 与 Sa-Token）
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:07
 * Package Name: org.epsda.common.operlog.config
 * Project Name: epsda-java-base
 */
@AutoConfiguration(after = {RabbitMqAutoConfiguration.class, ThreadPoolAutoConfiguration.class})
@ConditionalOnProperty(prefix = OperLogConstants.CONFIG_PREFIX, name = "enabled", havingValue = "true")
@EnableConfigurationProperties(OperLogProperties.class)
public class OperLogAutoConfiguration {

    /**
     * RabbitMQ 队列与异步事件发布器自动装配
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass({RabbitMessageSender.class, Queue.class})
    static class RabbitOperLogConfiguration {

        @Bean(name = OperLogConstants.QUEUE_BEAN_NAME)
        @ConditionalOnMissingBean(name = OperLogConstants.QUEUE_BEAN_NAME)
        public Queue epsdaOperLogQueue(OperLogProperties properties) {
            Assert.hasText(properties.getQueue(), "epsda.operlog.queue 不能为空");
            return QueueBuilder.durable(properties.getQueue().trim()).build();
        }

        @Bean
        @ConditionalOnBean(RabbitMessageSender.class)
        @ConditionalOnMissingBean(OperLogPublisher.class)
        public OperLogPublisher rabbitOperLogPublisher(
                RabbitMessageSender rabbitMessageSender,
                @Qualifier(OperLogConstants.QUEUE_BEAN_NAME) Queue queue,
                OperLogProperties properties,
                @Qualifier(OperLogConstants.THREAD_POOL_BEAN_NAME)
                ObjectProvider<ThreadPoolTaskExecutor> executorProvider) {
            return new RabbitOperLogPublisher(
                    rabbitMessageSender,
                    queue.getName(),
                    properties.isAsyncPublish(),
                    executorProvider.getIfAvailable()
            );
        }
    }

    /**
     * Sa-Token 多账号体系操作人上下文解析器自动装配
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnClass(StpKit.class)
    static class SaTokenOperatorConfiguration {

        @Bean
        @ConditionalOnMissingBean(OperatorContextResolver.class)
        public OperatorContextResolver saTokenOperatorContextResolver() {
            return new SaTokenOperatorContextResolver();
        }
    }

    /**
     * Servlet Web 环境下的操作日志 AOP 切面自动装配
     */
    @Configuration(proxyBeanMethods = false)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    @ConditionalOnClass({Aspect.class, HttpServletRequest.class})
    static class ServletOperLogAspectConfiguration {

        @Bean
        @ConditionalOnMissingBean(OperLogSanitizer.class)
        public OperLogSanitizer operLogSanitizer(OperLogProperties properties) {
            return new OperLogSanitizer(properties.getSensitiveFields());
        }

        @Bean
        @ConditionalOnMissingBean(OperLogAspect.class)
        public OperLogAspect operLogAspect(
                ObjectProvider<OperLogPublisher> operLogPublisherProvider,
                OperLogSanitizer sanitizer,
                OperLogProperties properties,
                ObjectProvider<OperatorContextResolver> resolverProvider,
                @Value("${spring.application.name:" + OperLogConstants.UNKNOWN_SERVICE_NAME + "}") String serviceName) {
            return new OperLogAspect(
                    operLogPublisherProvider,
                    sanitizer,
                    properties,
                    resolverProvider,
                    serviceName
            );
        }
    }
}
