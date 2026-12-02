package org.epsda.common.mail.config;

import org.epsda.common.mail.consumer.MailMessageConsumer;
import org.epsda.common.mail.service.MailService;
import org.epsda.common.rabbitmq.config.RabbitMqAutoConfiguration;
import org.epsda.common.rabbitmq.sender.RabbitMessageSender;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.mail.MailSenderAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.util.Assert;

/**
 * 邮件队列、发送服务和 SMTP 消费者的自动装配。
 */
@AutoConfiguration(after = {RabbitMqAutoConfiguration.class, MailSenderAutoConfiguration.class})
@ConditionalOnProperty(prefix = "epsda.mail", name = "enabled", havingValue = "true")
public class MailAutoConfiguration {

    @Bean
    public Queue epsdaMailQueue(@Value("${epsda.mail.queue:epsda.mail.send}") String queueName) {
        Assert.hasText(queueName, "epsda.mail.queue 不能为空");
        return QueueBuilder.durable(queueName.trim()).build();
    }

    @Bean
    public MailService epsdaMailService(RabbitMessageSender rabbitMessageSender,
                                        @Qualifier("epsdaMailQueue") Queue queue) {
        return new MailService(rabbitMessageSender, queue.getName());
    }

    @Bean
    public MailMessageConsumer epsdaMailMessageConsumer(JavaMailSender javaMailSender,
                                                        @Value("${spring.mail.username:}") String from) {
        Assert.hasText(from, "spring.mail.username 不能为空");
        return new MailMessageConsumer(javaMailSender, from.trim());
    }
}
