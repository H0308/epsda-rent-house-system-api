package org.epsda.common.mail.consumer;

import org.epsda.common.mail.model.MailMessage;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

/**
 * 消费邮件消息并通过 SMTP 发信。
 */
public class MailMessageConsumer {

    private final JavaMailSender javaMailSender;
    private final String from;

    public MailMessageConsumer(JavaMailSender javaMailSender, String from) {
        this.javaMailSender = javaMailSender;
        this.from = from;
    }

    @RabbitListener(queues = "#{@epsdaMailQueue.name}")
    public void send(MailMessage payload) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(payload.to());
        message.setSubject(payload.subject());
        message.setText(payload.content());
        javaMailSender.send(message);
    }
}
