package org.epsda.common.rabbitmq.sender;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.util.UUID;

/**
 * Created with IntelliJ IDEA.
 * Description: 基于 RabbitTemplate 的轻量消息发送器，统一补全消息标识与关联数据
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 12:30
 * Package Name: org.epsda.common.rabbitmq.sender
 * Project Name: epsda-java-base
 */
public class RabbitMessageSender {

    private final RabbitTemplate rabbitTemplate;

    /**
     * 构造消息发送器
     *
     * @param rabbitTemplate Spring AMQP 消息发送模板
     */
    public RabbitMessageSender(RabbitTemplate rabbitTemplate) {
        Assert.notNull(rabbitTemplate, "RabbitTemplate must not be null");
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * 发送消息并自动生成全局唯一消息标识
     *
     * @param exchange   目标交换机名称（使用默认交换机时传空字符串）
     * @param routingKey 路由键（扇出交换机可传空字符串）
     * @param payload    消息体对象
     * @return 本次发送使用的消息标识
     */
    public String send(String exchange, String routingKey, Object payload) {
        return send(exchange, routingKey, payload, null, null);
    }

    /**
     * 使用指定消息标识发送消息，标识为空白时自动生成 UUID
     *
     * @param exchange   目标交换机名称（使用默认交换机时传空字符串）
     * @param routingKey 路由键（扇出交换机可传空字符串）
     * @param payload    消息体对象
     * @param messageId  自定义消息标识
     * @return 实际使用的消息标识
     */
    public String send(String exchange, String routingKey, Object payload, String messageId) {
        return send(exchange, routingKey, payload, messageId, null);
    }

    /**
     * 发送消息并在发送前通过后置处理器追加自定义属性
     *
     * @param exchange      目标交换机名称（使用默认交换机时传空字符串）
     * @param routingKey    路由键（扇出交换机可传空字符串）
     * @param payload       消息体对象
     * @param postProcessor 消息发送前后置处理器，可为 {@code null}
     * @return 本次发送使用的消息标识
     */
    public String send(String exchange, String routingKey, Object payload, MessagePostProcessor postProcessor) {
        return send(exchange, routingKey, payload, null, postProcessor);
    }

    /**
     * 使用指定消息标识及后置处理器发送消息，确保 {@link CorrelationData} 与消息属性中的标识一致
     *
     * @param exchange      目标交换机名称（使用默认交换机时传空字符串）
     * @param routingKey    路由键（扇出交换机可传空字符串）
     * @param payload       消息体对象
     * @param messageId     自定义消息标识，为空白时自动生成 UUID
     * @param postProcessor 消息发送前后置处理器，可为 {@code null}
     * @return 实际使用的消息标识
     */
    public String send(
            String exchange,
            String routingKey,
            Object payload,
            String messageId,
            MessagePostProcessor postProcessor) {
        Assert.notNull(exchange, "Exchange must not be null");
        Assert.notNull(routingKey, "RoutingKey must not be null");
        Assert.notNull(payload, "Message payload must not be null");

        String resolvedMessageId = StringUtils.hasText(messageId) ? messageId : UUID.randomUUID().toString();
        CorrelationData correlationData = new CorrelationData(resolvedMessageId);

        MessagePostProcessor mergedPostProcessor = message -> {
            Message processed = message;
            processed.getMessageProperties().setMessageId(resolvedMessageId);
            if (postProcessor != null) {
                processed = postProcessor.postProcessMessage(processed);
                if (processed != null
                        && processed.getMessageProperties() != null
                        && !StringUtils.hasText(processed.getMessageProperties().getMessageId())) {
                    processed.getMessageProperties().setMessageId(resolvedMessageId);
                }
            }
            return processed;
        };

        rabbitTemplate.convertAndSend(exchange, routingKey, payload, mergedPostProcessor, correlationData);
        return resolvedMessageId;
    }
}
