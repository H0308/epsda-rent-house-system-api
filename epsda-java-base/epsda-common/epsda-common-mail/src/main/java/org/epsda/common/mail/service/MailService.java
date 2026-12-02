package org.epsda.common.mail.service;

import org.epsda.common.mail.model.MailMessage;
import org.epsda.common.rabbitmq.sender.RabbitMessageSender;

/**
 * 将纯文本邮件投递到 RabbitMQ，供业务服务异步发送。
 */
public class MailService {

    private final RabbitMessageSender rabbitMessageSender;
    private final String queueName;

    public MailService(RabbitMessageSender rabbitMessageSender, String queueName) {
        this.rabbitMessageSender = rabbitMessageSender;
        this.queueName = queueName;
    }

    /**
     * 投递邮件。通过 RabbitMQ 默认交换机按队列名称路由。
     *
     * @param to      收件人邮箱
     * @param subject 邮件主题
     * @param content 纯文本正文
     * @return RabbitMQ 消息标识
     */
    public String sendText(String to, String subject, String content) {
        return rabbitMessageSender.send("", queueName, new MailMessage(to, subject, content));
    }
}
