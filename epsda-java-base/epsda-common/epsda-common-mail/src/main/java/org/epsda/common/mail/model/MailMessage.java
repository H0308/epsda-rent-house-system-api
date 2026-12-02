package org.epsda.common.mail.model;

import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import org.springframework.util.Assert;

/**
 * RabbitMQ 中传递的纯文本邮件。
 */
public record MailMessage(String to, String subject, String content) {

    public MailMessage {
        Assert.hasText(to, "收件人邮箱不能为空");
        Assert.hasText(subject, "邮件主题不能为空");
        Assert.isTrue(subject.indexOf('\r') < 0 && subject.indexOf('\n') < 0, "邮件主题不能包含换行");
        Assert.hasText(content, "邮件正文不能为空");

        to = to.trim();
        try {
            InternetAddress address = new InternetAddress(to, true);
            Assert.isTrue(!address.isGroup() && to.equals(address.getAddress())
                    && to.indexOf('@') > 0, "请提供一个收件人邮箱地址");
        } catch (AddressException exception) {
            throw new IllegalArgumentException("收件人邮箱格式不正确");
        }
    }

    @Override
    public String toString() {
        return "MailMessage";
    }
}
