# epsda-common-biz-exception

业务异常体系与 Servlet 全局异常处理模块，依赖 `epsda-common-domain`、`spring-boot-starter-web` 与 `sa-token-core`，并通过 Spring Boot 3 自动装配机制（`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`）自动注册 `BizExceptionAutoConfiguration`。

## 引入依赖

版本已由根工程父 POM 的 `dependencyManagement` 统一管理，Servlet 微服务直接引入即可：

```xml
<dependency>
    <groupId>org.epsda</groupId>
    <artifactId>epsda-common-biz-exception</artifactId>
</dependency>
```

## 自动装配机制

自动装配类 `org.epsda.common.bizexception.config.BizExceptionAutoConfiguration` 标注了 `@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)`，仅在 Servlet Web 应用中生效，不会在 WebFlux 网关触发装配。模块在 `@ConditionalOnMissingBean(ServletExceptionHandler.class)` 条件下注册默认的全局异常处理器 `ServletExceptionHandler`，业务服务可注册自定义同类 Bean 覆盖默认行为。

## 异常类体系

| 异常类 | 父类 | 用途说明 |
| :--- | :--- | :--- |
| `BusinessException` | `RuntimeException` | 全站业务异常父类，构造时强制要求非 `ResultCode.SUCCESS` 的错误码；业务代码中不直接抛出该基类，而是使用对应模块子类 |
| `AuthException` | `BusinessException` | 用户鉴权与 RBAC 模块专属业务异常 |
| `SystemException` | `BusinessException` | 系统基础元数据模块专属业务异常 |
| `IdempotentException` | `BusinessException` | 接口防重复提交与幂等校验异常（无参构造默认使用 `ResultCode.TOO_MANY_REQUESTS`） |
| `OssException` | `RuntimeException` | 阿里云 OSS 基础设施操作异常，与业务异常体系解耦，携带可选的第三方 `code`，由业务层按需捕获转译或交由兜底处理器处理 |

## `ServletExceptionHandler` 异常映射

`org.epsda.common.bizexception.handler.ServletExceptionHandler`（`@RestControllerAdvice`）统一拦截以下异常并返回 `ResultWrapper<Void>` JSON：

| 捕获异常类型 | 响应 HTTP 状态码 | 返回 `ResultCode` |
| :--- | :--- | :--- |
| `BusinessException`（及其子类） | `resultCode.httpStatusValue()` | 异常自身携带的 `ResultCode` |
| `MethodArgumentNotValidException` | `400` | `INVALID_PARAMETER` |
| `HttpMessageNotReadableException`、`TypeMismatchException`、`MissingServletRequestPartException`、`MultipartException` | `400` | `INVALID_PARAMETER` |
| `MaxUploadSizeExceededException` | `413` | `CONTENT_TOO_LARGE` |
| `NotLoginException` | `401` | `UNAUTHENTICATED` |
| `NotPermissionException`、`NotRoleException`、`DisableServiceException` | `403` | `FORBIDDEN` |
| `NoHandlerFoundException`、`NoResourceFoundException` | `404` | `RESOURCE_NOT_FOUND` |
| `Exception`、`ConversionNotSupportedException`（兜底） | 若为 `ErrorResponse` 则沿用其状态码与响应头，否则 `500` | `ResultCode.forErrorStatus(status)`（不向前端泄露内部异常堆栈） |

## 使用约束

新增业务模块时，应先在 `epsda-common-domain` 的 `ResultCode` 中按百位分段登记模块业务错误码，再在本模块下创建继承自 `BusinessException` 的专属异常类（如 `OrderException`）。客户端输入或业务规则校验失败应映射为 `4xx` 业务异常，第三方基础设施故障不直接向外暴露底层异常细节。
