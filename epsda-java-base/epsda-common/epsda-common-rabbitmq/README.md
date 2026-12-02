# epsda-common-rabbitmq

基于 Spring Boot AMQP（`spring-boot-starter-amqp`）封装的公共 RabbitMQ 基础模块，通过 Spring Boot 3 自动装配机制（`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`）自动注册 `RabbitMqAutoConfiguration`、`RabbitMqProperties` 与轻量发送门面 `RabbitMessageSender`。

本模块定位为薄而稳的基础增强层，聚焦统一 JSON 序列化、发送端防丢告警、消费端防毒丸死循环与基础元数据补齐，不隐藏 Spring AMQP 原生能力，也不在公共模块内硬编码具体业务的交换机与队列。

## 引入依赖

版本已由根工程父 POM 的 `dependencyManagement` 统一管理，业务微服务直接引入即可，无需再单独引入 `spring-boot-starter-amqp`：

```xml
<dependency>
    <groupId>org.epsda</groupId>
    <artifactId>epsda-common-rabbitmq</artifactId>
</dependency>
```

## 自动装配内容与配置接口说明

自动装配类为 `org.epsda.common.rabbitmq.config.RabbitMqAutoConfiguration`，通过 `@AutoConfiguration(after = RabbitAutoConfiguration.class)` 在 Spring Boot 原生 RabbitMQ 自动装配之后解析，并受类路径条件 `@ConditionalOnClass({RabbitTemplate.class, Channel.class})` 以及总开关 `epsda.rabbitmq.enabled` 控制。模块内部共注册了以下六个配置入口：

### rabbitMessageConverter

- 返回类型：`MessageConverter`（实现类为 `Jackson2JsonMessageConverter`）
- 生效条件：`@ConditionalOnMissingBean(MessageConverter.class)`
- 具体作用：基于 `JsonUtil.copyObjectMapper()` 构建独立的 `ObjectMapper` 副本并注册 JSON 消息转换器，替代 Spring AMQP 默认的 JDK 序列化。其日期时间格式（`LocalDateTime`、`LocalDate`、`LocalTime`）、忽略未知字段以及空值策略与全局 `JsonUtil` 保持一致，且不影响全局共享的 `ObjectMapper` 实例。Spring Boot 会自动将该转换器同时注入 `RabbitTemplate` 与 `@RabbitListener` 监听容器工厂。若业务服务自定义了 `MessageConverter` Bean，本 Bean 会自动退让。

### defaultRabbitConfirmCallback

- 返回类型：`RabbitTemplate.ConfirmCallback`
- 生效条件：`@ConditionalOnMissingBean(RabbitTemplate.ConfirmCallback.class)`，且 `epsda.rabbitmq.enable-default-callbacks` 为 `true`（默认开启）
- 具体作用：处理 Broker 返回的 Publisher Confirm 确认结果。当投递失败（`ack` 为 `false`）时，输出包含 `correlationId` 与失败原因 `cause` 的 `ERROR` 日志；当投递成功（`ack` 为 `true`）且日志级别开启 `DEBUG` 时，输出确认调试日志。若业务服务需要把发送失败写入补偿表或对接告警，只需自行声明一个 `RabbitTemplate.ConfirmCallback` Bean 即可替换默认实现。

### defaultRabbitReturnsCallback

- 返回类型：`RabbitTemplate.ReturnsCallback`
- 生效条件：`@ConditionalOnMissingBean(RabbitTemplate.ReturnsCallback.class)`，且 `epsda.rabbitmq.enable-default-callbacks` 为 `true`（默认开启）
- 具体作用：处理交换机无法将消息路由到任何队列时由 Broker 退回的消息。回调会记录包含 `messageId`、`exchange`、`routingKey`、`replyCode`、`replyText` 以及消息体字节长度 `bodyLength` 的 `ERROR` 日志（不直接输出完整消息体内容，避免敏感数据泄露或大报文刷屏）。业务服务可通过声明自定义 `RabbitTemplate.ReturnsCallback` Bean 替换默认实现。

### epsdaRabbitTemplateCustomizer

- 返回类型：`RabbitTemplateCustomizer`
- 生效条件：随 `RabbitMqAutoConfiguration` 自动生效
- 具体作用：在不重写 `RabbitTemplate` Bean 的前提下，对默认 `RabbitTemplate` 进行三项增量增强。第一，读取 Spring Boot 原生配置 `spring.rabbitmq.template.mandatory`，若用户未显式配置则默认开启 `rabbitTemplate.setMandatory(true)`，确保不可路由消息能够触发退回机制。第二，添加发送前置处理器（`BeforePublishPostProcessor`），在消息发出前检查 `MessageProperties`，若 `messageId` 为空则自动补齐 UUID，若 `timestamp` 为空则填入当前时间，若 `deliveryMode` 为空则设为持久化（`MessageDeliveryMode.PERSISTENT`）。第三，检测容器中是否存在唯一的 `RabbitTemplate.ConfirmCallback` 和 `RabbitTemplate.ReturnsCallback` Bean，存在则绑定到 `RabbitTemplate`。

### epsdaSimpleRabbitContainerCustomizer

- 返回类型：`ContainerCustomizer<SimpleMessageListenerContainer>`
- 生效条件：`@ConditionalOnMissingBean(ContainerCustomizer.class)`
- 具体作用：定制默认的 Simple 监听容器。读取 Spring Boot 原生配置 `spring.rabbitmq.listener.simple.default-requeue-rejected`，仅在用户未显式配置该项时，将容器的 `defaultRequeueRejected` 设置为 `epsda.rabbitmq.default-requeue-rejected` 的值（默认 `false`），防止消息反序列化失败或确定性业务异常导致毒丸消息无限重新入队。若业务服务自定义了 `ContainerCustomizer` Bean，本 Bean 会自动退让以避免容器定制器冲突。

### rabbitMessageSender

- 返回类型：`RabbitMessageSender`
- 生效条件：`@ConditionalOnBean(RabbitTemplate.class)` 且 `@ConditionalOnMissingBean(RabbitMessageSender.class)`
- 具体作用：当容器中存在 `RabbitTemplate` 时，注册面向业务层的轻量消息发送门面 `RabbitMessageSender`。若业务服务排除了 `RabbitAutoConfiguration` 且未提供自定义 `RabbitTemplate`，该 Bean 会安全跳过而不会导致启动报错。

## 配置属性说明

### 模块自定义属性（`epsda.rabbitmq`）

对应属性类 `org.epsda.common.rabbitmq.config.RabbitMqProperties`：

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `epsda.rabbitmq.enabled` | `true` | 模块总开关，设为 `false` 时关闭整个 `RabbitMqAutoConfiguration` 自动装配 |
| `epsda.rabbitmq.default-requeue-rejected` | `false` | 消费异常且未显式配置 `spring.rabbitmq.listener.simple.default-requeue-rejected` 时，默认是否重新入队。设为 `false` 时异常消息会被直接拒绝（若队列绑定了死信交换机则自动进入死信队列） |
| `epsda.rabbitmq.enable-default-callbacks` | `true` | 是否注册默认的 Confirm 与 Returns 错误日志回调 Bean。若业务希望自行通过代码手动调用 `rabbitTemplate.setConfirmCallback` / `setReturnsCallback`，可设为 `false` 关闭默认回调注册 |

### 联动的 Spring Boot 原生属性（`spring.rabbitmq`）

本模块不重复封装连接参数和重试参数，但会在自动装配过程中读取或依赖以下原生配置：

| 配置项 | 读取 / 联动方式 | 说明 |
| --- | --- | --- |
| `spring.rabbitmq.template.mandatory` | 模块直接读取 | 未配置时模块默认将 `RabbitTemplate` 的 `mandatory` 设为 `true`；若业务在配置文件中显式指定了 `true` 或 `false`，则完全以业务配置为准 |
| `spring.rabbitmq.listener.simple.default-requeue-rejected` | 模块直接读取 | 未配置时由 `epsda.rabbitmq.default-requeue-rejected` 生效；若业务显式指定了该项，则优先尊重原生配置 |
| `spring.rabbitmq.publisher-confirm-type` | 原生联动 | Spring Boot 原生默认不开启发布确认，业务需配置为 `correlated` 后，`ConfirmCallback` 才会真正收到 Broker 的确认回调 |
| `spring.rabbitmq.publisher-returns` | 原生联动 | Spring Boot 原生默认为 `false`，业务需配置为 `true` 后，`ReturnsCallback` 才会真正收到路由失败退回回调 |
| `spring.rabbitmq.listener.simple.retry.*` | 原生联动 | 控制消费端本地重试（如 `enabled`、`max-attempts`、`initial-interval`、`multiplier`）；重试耗尽后结合默认关闭的重入队策略进入死信或拒绝丢弃 |

## 业务微服务配置模板

在业务微服务的 `application.yml`（或 Nacos 配置中心）中按需配置连接信息与可靠性参数，模块自定义项仅在需要偏离默认行为时再显式书写：

```yaml
spring:
  rabbitmq:
    host: ${RABBITMQ_HOST:127.0.0.1}
    port: ${RABBITMQ_PORT:5672}
    username: ${RABBITMQ_USERNAME:guest}
    password: ${RABBITMQ_PASSWORD:guest}
    virtual-host: ${RABBITMQ_VHOST:/}
    publisher-confirm-type: correlated
    publisher-returns: true
    listener:
      simple:
        prefetch: 10
        retry:
          enabled: true
          max-attempts: 3
          initial-interval: 1000ms
          multiplier: 2.0

epsda:
  rabbitmq:
    enabled: true
    default-requeue-rejected: false
    enable-default-callbacks: true
```

## 发送接口说明（`RabbitMessageSender`）

发送工具类位于 `org.epsda.common.rabbitmq.sender.RabbitMessageSender`，构造器接收非空的 `RabbitTemplate` 实例。该类封装了四个 `send` 重载方法，业务方依然可以随时直接使用原生 `RabbitTemplate`。

### 接口清单

| 方法签名 | 参数说明 | 返回值 |
| --- | --- | --- |
| `send(String exchange, String routingKey, Object payload)` | 目标交换机、路由键、消息体对象；自动生成 UUID 作为消息标识 | 本次生成的 `messageId` |
| `send(String exchange, String routingKey, Object payload, String messageId)` | 目标交换机、路由键、消息体对象、自定义消息标识（为空白时自动回退为 UUID） | 实际使用的 `messageId` |
| `send(String exchange, String routingKey, Object payload, MessagePostProcessor postProcessor)` | 目标交换机、路由键、消息体对象、发送前后置处理器（可为 `null`）；自动生成 UUID 作为消息标识 | 本次生成的 `messageId` |
| `send(String exchange, String routingKey, Object payload, String messageId, MessagePostProcessor postProcessor)` | 完整参数入口，同时支持自定义消息标识与发送前后置处理器 | 实际使用的 `messageId` |

### 内部执行逻辑

所有重载最终统一汇聚到五参数 `send` 方法，按以下顺序执行：

1. 参数非空校验：校验 `exchange`、`routingKey` 与 `payload` 均不得为 `null`（`exchange` 与 `routingKey` 允许传空字符串 `""`，以兼容默认交换机与 Fanout 交换机场景）。
2. 统一消息标识与关联数据：若 `messageId` 有非空白内容则沿用，否则生成随机 UUID，并使用该标识构造 `CorrelationData`，确保 Broker Confirm 回调中的 `correlationId` 与消息属性中的 `messageId` 严格一致。
3. 合并后置处理器：先将确定的 `messageId` 写入消息属性 `MessageProperties`，若调用方传入了自定义 `MessagePostProcessor`（例如追加自定义 Header 或单条消息 `expiration`）则继续执行；若自定义处理器返回了新消息对象且未设置 `messageId`，则自动补回该标识。
4. 委托发送并返回：调用 `rabbitTemplate.convertAndSend(exchange, routingKey, payload, mergedPostProcessor, correlationData)` 完成 JSON 序列化、前置元数据兜底与消息投递，并返回本次实际使用的 `messageId` 供业务记日志或关联追踪。

## 使用说明与拓展约定

交换机、队列、死信队列与绑定关系由各业务服务自行声明，跨微服务通信时建议将事件 DTO、交换机名称与路由键常量放在发布方的 `*-api` 模块中共享，业务队列与死信绑定则由各消费方自行声明与维护。

生产端注入 `RabbitMessageSender` 调用 `send` 即可发送业务 DTO；消费端直接使用原生 `@RabbitListener` 接收具体业务 DTO 对象，需要获取消息唯一标识做日志排查或幂等校验时，在监听方法参数中添加 `@Header(name = AmqpHeaders.MESSAGE_ID, required = false) String messageId` 即可。

如需接管任意默认行为，业务微服务可直接声明对应的 `MessageConverter`、`RabbitTemplate.ConfirmCallback`、`RabbitTemplate.ReturnsCallback`、`ContainerCustomizer` 或 `RabbitMessageSender` Bean 覆盖默认实现；若仅需调整单个服务的重入队或 `mandatory` 行为，直接在 `spring.rabbitmq.*` 中显式配置对应项即可。
