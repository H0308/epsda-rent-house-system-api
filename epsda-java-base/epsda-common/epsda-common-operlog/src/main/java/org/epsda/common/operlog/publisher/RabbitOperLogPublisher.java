package org.epsda.common.operlog.publisher;

import org.epsda.common.operlog.constants.OperLogConstants;
import org.epsda.common.operlog.model.OperLogEvent;
import org.epsda.common.rabbitmq.sender.RabbitMessageSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.Assert;

import java.util.concurrent.Executor;

/**
 * Created with IntelliJ IDEA.
 * Description: 基于 RabbitMQ 的异步操作日志事件发布器
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:03
 * Package Name: org.epsda.common.operlog.publisher
 * Project Name: epsda-java-base
 */
public class RabbitOperLogPublisher implements OperLogPublisher {

    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitOperLogPublisher.class);

    private final RabbitMessageSender rabbitMessageSender;
    private final String queueName;
    private final boolean asyncPublish;
    private final Executor executor;

    public RabbitOperLogPublisher(RabbitMessageSender rabbitMessageSender,
                                  String queueName,
                                  boolean asyncPublish,
                                  Executor executor) {
        Assert.notNull(rabbitMessageSender, "RabbitMessageSender must not be null");
        Assert.hasText(queueName, "OperLog queueName must not be blank");
        this.rabbitMessageSender = rabbitMessageSender;
        this.queueName = queueName.trim();
        this.asyncPublish = asyncPublish;
        this.executor = executor;
    }

    @Override
    public void publish(OperLogEvent event) {
        if (event == null) {
            return;
        }
        if (asyncPublish && executor != null) {
            try {
                executor.execute(() -> sendSafely(event));
                return;
            } catch (Exception ex) {
                LOGGER.warn("提交操作日志异步投递任务失败，已忽略本次日志上报，eventId={}，原因={}",
                        event.getEventId(), ex.getMessage());
                return;
            }
        }
        sendSafely(event);
    }

    private void sendSafely(OperLogEvent event) {
        try {
            rabbitMessageSender.send(
                    OperLogConstants.DEFAULT_EXCHANGE,
                    queueName,
                    event,
                    event.getEventId()
            );
        } catch (Exception ex) {
            LOGGER.warn("发送操作日志事件到 RabbitMQ 失败，eventId={}，queue={}，原因={}",
                    event.getEventId(), queueName, ex.getMessage());
        }
    }
}
