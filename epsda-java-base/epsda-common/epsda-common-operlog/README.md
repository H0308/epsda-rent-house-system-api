# epsda-common-operlog

面向 Servlet 微服务的操作日志公共采集模块，通过 `@OperLog` 注解与 Spring AOP 在主请求线程中完成上下文采样、敏感字段脱敏与报文截断，随后经公共线程池与 `RabbitMessageSender` 异步投递至 RabbitMQ 持久队列，由 `epsda-system-service` 消费落库。

## 依赖引入

在业务微服务 `pom.xml` 中引入本模块以及 AOP 与 RabbitMQ 基础设施（版本统一由根 POM 托管，不写 `<version>`）：

```xml
<dependency>
    <groupId>org.epsda</groupId>
    <artifactId>epsda-common-operlog</artifactId>
</dependency>
<dependency>
    <groupId>org.epsda</groupId>
    <artifactId>epsda-common-rabbitmq</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>
```

## 配置属性（`epsda.operlog`）

模块默认关闭，业务服务需配置 RabbitMQ 连接并显式启用：

```yaml
epsda:
  operlog:
    enabled: true
    queue: epsda.operlog.record
```

| 配置项 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `epsda.operlog.enabled` | `false` | 是否启用操作日志采集与 RabbitMQ 队列自动声明 |
| `epsda.operlog.queue` | `epsda.operlog.record` | 操作日志 RabbitMQ 持久队列名称（生产端与消费端须一致） |
| `epsda.operlog.async-publish` | `true` | 是否经公共异步线程池投递至 RabbitMQ，隔离 MQ 网络抖动 |
| `epsda.operlog.max-param-length` | `4000` | 请求参数 JSON 最大保留字符数，超出部分自动截断 |
| `epsda.operlog.max-result-length` | `2000` | 响应摘要 JSON 最大保留字符数，超出部分自动截断 |
| `epsda.operlog.max-error-length` | `1000` | 异常摘要最大保留字符数，超出部分自动截断 |
| `epsda.operlog.sensitive-fields` | 密码、验证码、令牌等内置列表 | 需统一替换为 `******` 的敏感字段名列表（不区分大小写与下划线） |

## 使用方式

在控制器接口方法上标注 `@OperLog`，当 `title` 留空时自动回退读取同方法 Swagger `@Operation(summary)`：

```java
@Operation(summary = "新增角色")
@OperLog(module = "角色管理", type = OperType.CREATE)
@PostMapping("/create")
public ResultWrapper<String> create(@Valid @RequestBody RoleSaveRequest request) {
    return ResultWrapper.success(String.valueOf(roleManageService.createRole(request)));
}
```

## 设计约束

- 切面在 `proceed()` 前后各尝试采样一次 `StpKit` 操作人快照，确保管理员与普通用户的登录、登出及常规接口均可准确归属操作人。
- `ServletRequest`、`ServletResponse`、`BindingResult` 及 I/O 流等不可序列化参数自动忽略；`MultipartFile` 仅记录文件名、类型与字节数。
- 日志构建与异步发送全链路异常隔离，任何序列化或 MQ 故障均只记录告警日志，绝不打断主业务流程。
