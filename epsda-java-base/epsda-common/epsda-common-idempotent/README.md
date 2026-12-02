# epsda-common-idempotent

面向 Servlet 微服务的接口防重复提交与幂等公共模块，通过 `@Idempotent` 注解、Spring AOP 与 Redis `SET NX PX` + Lua 原子比较删除，为管理端与公开写接口提供短时间窗防重与并发互斥能力，并预留 `HEADER_KEY` 严格幂等策略扩展位。

## 依赖引入

在业务微服务 `pom.xml` 中引入本模块以及 Redis 与 AOP 基础设施（版本统一由根 POM 托管，不写 `<version>`）：

```xml
<dependency>
    <groupId>org.epsda</groupId>
    <artifactId>epsda-common-idempotent</artifactId>
</dependency>
<dependency>
    <groupId>org.epsda</groupId>
    <artifactId>epsda-common-redis</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>
```

## 配置属性（`epsda.idempotent`）

模块默认开启（`matchIfMissing = true`），业务服务可按需在配置文件中调整以下参数：

| 配置项 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `epsda.idempotent.enabled` | `true` | 是否启用接口防重复提交切面 |
| `epsda.idempotent.key-prefix` | `epsda:idempotent:` | Redis 防重占位 Key 前缀 |
| `epsda.idempotent.default-interval-ms` | `3000` | 注解未显式指定 `interval` 时的默认防重窗口（毫秒） |
| `epsda.idempotent.header-name` | `Idempotency-Key` | 预留 `HEADER_KEY` 严格幂等模式使用的请求头名称 |
| `epsda.idempotent.fail-open` | `true` | Redis 不可用或异常时是否降级放行，避免缓存抖动阻塞全站写接口 |

## 使用方式

### 默认短窗防重（按操作人 + 路由 + 请求入参摘要）

```java
@Operation(summary = "新增角色")
@Idempotent
@OperLog(module = "角色管理", type = OperType.CREATE)
@PostMapping("/create")
public ResultWrapper<String> create(@Valid @RequestBody RoleSaveRequest request) {
    return ResultWrapper.success(String.valueOf(roleManageService.createRole(request)));
}
```

### 指定 SpEL 业务键与全局并发互斥

```java
@Operation(summary = "按字典编码刷新单个字典两级缓存")
@Idempotent(key = "#dictCode", interval = 10, timeUnit = TimeUnit.SECONDS, includeOperator = false, delOnSuccess = true)
@OperLog(module = "字典缓存管理", type = OperType.CACHE)
@PostMapping("/refresh/{dictCode}")
public ResultWrapper<Void> refreshByCode(@PathVariable String dictCode) {
    dictCacheService.refreshByCode(dictCode);
    return ResultWrapper.success();
}
```

## 设计约束

- **切面顺序与审计联动**：`IdempotentAspect` 的优先级为 `Ordered.HIGHEST_PRECEDENCE + 200`，位于 `OperLogAspect`（`Ordered.HIGHEST_PRECEDENCE + 100`）内层。重复提交被拦截时抛出 `IdempotentException`（默认返回 `ResultCode.TOO_MANY_REQUESTS`，即 `A429000` / HTTP `429`），同时由外层 `OperLogAspect` 捕获并记录本次失败操作日志。
- **并发安全释放**：占坑时写入随机 UUID 令牌，仅当业务抛出异常且 `delOnError = true` 或业务成功且 `delOnSuccess = true` 时通过 `RedisService.compareAndDelete` 原子比对删除，防止慢请求误删后续请求的占位 Key。
- **策略扩展**：核心逻辑由 `IdempotentStrategy` 接口抽象，当前默认提供 `REPEAT_SUBMIT` 实现；后续接入订单、支付等强状态业务时，可实现 `IdempotentMode.HEADER_KEY` 对应的策略 Bean 并自动注册。
