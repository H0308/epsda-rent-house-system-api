# epsda-common-mail

供业务服务异步发送纯文本邮件。业务调用 `MailService.sendText(to, subject, content)` 后，模块通过现有的 `RabbitMessageSender` 投递消息，监听器消费后使用 Spring Mail 发信。返回值是 RabbitMQ 消息标识，SMTP 发送在消费阶段执行。

## 接入

业务服务引入依赖，版本由根 POM 管理。

```xml
<dependency>
    <groupId>org.epsda</groupId>
    <artifactId>epsda-common-mail</artifactId>
</dependency>
```

模块默认关闭。使用邮件的服务保留项目已有的 `spring.rabbitmq.*` 连接配置，并追加以下配置。发件地址使用完整的 QQ 邮箱地址，SMTP 授权码通过环境变量或配置中心提供。

```yaml
epsda:
  mail:
    enabled: true
    queue: epsda.mail.send

spring:
  mail:
    host: smtp.qq.com
    port: 465
    username: ${QQ_MAIL_USERNAME}
    password: ${QQ_MAIL_AUTH_CODE}
    default-encoding: UTF-8
    properties:
      "[mail.smtp.auth]": true
      "[mail.smtp.ssl.enable]": true
      "[mail.smtp.ssl.checkserveridentity]": true
      "[mail.smtp.connectiontimeout]": 5000
      "[mail.smtp.timeout]": 5000
      "[mail.smtp.writetimeout]": 5000
```

模块声明持久队列，并通过默认交换机按队列名投递。共享同一个 RabbitMQ 虚拟主机的服务如果使用不同 QQ 发件账号，应为各自的部署配置不同的队列名。同一服务的多个实例使用相同队列名。

在业务服务中注入 `org.epsda.common.mail.service.MailService` 后调用。

```java
String messageId = mailService.sendText("recipient@example.com", "邮件主题", "纯文本正文");
```

发布确认、退回日志和消费重试沿用 [RabbitMQ 公共模块配置](../epsda-common-rabbitmq/README.md)。SMTP 发送异常交由监听容器按该配置处理。
