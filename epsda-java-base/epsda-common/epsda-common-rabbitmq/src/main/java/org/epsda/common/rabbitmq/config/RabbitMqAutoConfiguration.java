package org.epsda.common.rabbitmq.config;

import com.rabbitmq.client.Channel;
import org.epsda.common.core.utils.JsonUtil;
import org.epsda.common.rabbitmq.sender.RabbitMessageSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.config.ContainerCustomizer;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.amqp.RabbitProperties;
import org.springframework.boot.autoconfigure.amqp.RabbitTemplateCustomizer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.UUID;

/**
 * Created with IntelliJ IDEA.
 * Description: RabbitMQ 公共基础自动装配配置类
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 12:30
 * Package Name: org.epsda.common.rabbitmq.config
 * Project Name: epsda-java-base
 */
@AutoConfiguration(after = RabbitAutoConfiguration.class)
@ConditionalOnClass({RabbitTemplate.class, Channel.class})
@ConditionalOnProperty(prefix = "epsda.rabbitmq", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(RabbitMqProperties.class)
public class RabbitMqAutoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(RabbitMqAutoConfiguration.class);

    /**
     * 注册基于 Jackson 的统一消息转换器，与全局 {@link JsonUtil} 保持一致的序列化规则
     *
     * @return JSON 消息转换器
     */
    @Bean
    @ConditionalOnMissingBean(MessageConverter.class)
    public MessageConverter rabbitMessageConverter() {
        return new Jackson2JsonMessageConverter(JsonUtil.copyObjectMapper());
    }

    /**
     * 注册默认的 Publisher Confirm 回调，仅记录投递失败告警与调试日志
     *
     * @return 默认发送确认回调
     */
    @Bean
    @ConditionalOnMissingBean(RabbitTemplate.ConfirmCallback.class)
    @ConditionalOnProperty(
            prefix = "epsda.rabbitmq",
            name = "enable-default-callbacks",
            havingValue = "true",
            matchIfMissing = true
    )
    public RabbitTemplate.ConfirmCallback defaultRabbitConfirmCallback() {
        return (correlationData, ack, cause) -> {
            String correlationId = correlationData != null ? correlationData.getId() : null;
            if (!ack) {
                log.error("RabbitMQ message confirm failed, correlationId={}, cause={}", correlationId, cause);
                return;
            }
            if (log.isDebugEnabled()) {
                log.debug("RabbitMQ message confirmed, correlationId={}", correlationId);
            }
        };
    }

    /**
     * 注册默认的 Publisher Returns 回调，记录无法路由到队列的消息摘要
     *
     * @return 默认路由退回回调
     */
    @Bean
    @ConditionalOnMissingBean(RabbitTemplate.ReturnsCallback.class)
    @ConditionalOnProperty(
            prefix = "epsda.rabbitmq",
            name = "enable-default-callbacks",
            havingValue = "true",
            matchIfMissing = true
    )
    public RabbitTemplate.ReturnsCallback defaultRabbitReturnsCallback() {
        return returned -> {
            MessageProperties messageProperties = returned.getMessage().getMessageProperties();
            String messageId = messageProperties != null ? messageProperties.getMessageId() : null;
            byte[] body = returned.getMessage().getBody();
            int bodyLength = body != null ? body.length : 0;
            log.error(
                    "RabbitMQ message returned without route, messageId={}, exchange={}, routingKey={}, "
                            + "replyCode={}, replyText={}, bodyLength={}",
                    messageId,
                    returned.getExchange(),
                    returned.getRoutingKey(),
                    returned.getReplyCode(),
                    returned.getReplyText(),
                    bodyLength
            );
        };
    }

    /**
     * 增强默认 {@link RabbitTemplate}：自动补齐消息基础元数据、默认开启 mandatory 并挂载发送回调
     *
     * @param rabbitPropertiesProvider Spring Boot 原生 RabbitMQ 配置提供者
     * @param confirmCallbackProvider  Confirm 回调提供者
     * @param returnsCallbackProvider  Returns 回调提供者
     * @return {@link RabbitTemplate} 定制器
     */
    @Bean
    public RabbitTemplateCustomizer epsdaRabbitTemplateCustomizer(
            ObjectProvider<RabbitProperties> rabbitPropertiesProvider,
            ObjectProvider<RabbitTemplate.ConfirmCallback> confirmCallbackProvider,
            ObjectProvider<RabbitTemplate.ReturnsCallback> returnsCallbackProvider) {
        return rabbitTemplate -> {
            RabbitProperties springRabbitProperties = rabbitPropertiesProvider.getIfAvailable();
            if (springRabbitProperties == null || springRabbitProperties.getTemplate().getMandatory() == null) {
                rabbitTemplate.setMandatory(true);
            }

            rabbitTemplate.addBeforePublishPostProcessors(message -> {
                MessageProperties messageProperties = message.getMessageProperties();
                if (messageProperties == null) {
                    return message;
                }
                if (!StringUtils.hasText(messageProperties.getMessageId())) {
                    messageProperties.setMessageId(UUID.randomUUID().toString());
                }
                if (messageProperties.getTimestamp() == null) {
                    messageProperties.setTimestamp(new Date());
                }
                if (messageProperties.getDeliveryMode() == null) {
                    messageProperties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                }
                return message;
            });

            confirmCallbackProvider.ifUnique(rabbitTemplate::setConfirmCallback);
            returnsCallbackProvider.ifUnique(rabbitTemplate::setReturnsCallback);
        };
    }

    /**
     * 定制默认监听容器：在用户未显式配置原生重入队参数时，关闭异常自动重入队以防止毒丸消息死循环
     *
     * @param properties               当前模块配置属性
     * @param rabbitPropertiesProvider Spring Boot 原生 RabbitMQ 配置提供者
     * @return Simple 监听容器定制器
     */
    @Bean
    @ConditionalOnMissingBean(ContainerCustomizer.class)
    public ContainerCustomizer<SimpleMessageListenerContainer> epsdaSimpleRabbitContainerCustomizer(
            RabbitMqProperties properties,
            ObjectProvider<RabbitProperties> rabbitPropertiesProvider) {
        return container -> {
            RabbitProperties springRabbitProperties = rabbitPropertiesProvider.getIfAvailable();
            Boolean configuredRequeue = springRabbitProperties != null
                    ? springRabbitProperties.getListener().getSimple().getDefaultRequeueRejected()
                    : null;
            if (configuredRequeue == null) {
                container.setDefaultRequeueRejected(properties.isDefaultRequeueRejected());
            }
        };
    }

    /**
     * 注册轻量消息发送门面
     *
     * @param rabbitTemplate Spring AMQP 模板
     * @return RabbitMQ 消息发送器
     */
    @Bean
    @ConditionalOnBean(RabbitTemplate.class)
    @ConditionalOnMissingBean(RabbitMessageSender.class)
    public RabbitMessageSender rabbitMessageSender(RabbitTemplate rabbitTemplate) {
        return new RabbitMessageSender(rabbitTemplate);
    }
}
