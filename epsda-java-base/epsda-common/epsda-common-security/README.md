# epsda-common-security

基于 Sa-Token 1.42.0 与 JWT Simple 模式封装的公共安全鉴权模块，通过 Spring Boot 3 自动装配机制（`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`）为业务微服务与 WebFlux 网关提供统一的多账号体系、组合鉴权注解、Redis RBAC 权限读取、MyBatis Plus 多账号操作人解析及下游网关 HMAC 签名校验。

## 引入依赖

版本由根 POM 的 `dependencyManagement` 统一管理：

```xml
<dependency>
    <groupId>org.epsda</groupId>
    <artifactId>epsda-common-security</artifactId>
</dependency>
```

模块对 `spring-boot-starter-web`、`sa-token-spring-boot3-starter`、`epsda-common-redis` 与 `epsda-common-mybatis-plus` 均声明为 `<optional>true</optional>`，并在自动配置中通过条件注解隔离，因此可同时被 Servlet 业务微服务与 WebFlux 网关安全引入。

## 自动装配内容

- **多账号 JWT Simple 注册与注解合并**：启动时自动调用 `StpKit.registerAll()` 注册 `ADMIN`（`admin`）与 `USER`（`user`）两套 `StpLogicJwtForSimple`，并将 `SaAnnotationStrategy.instance.getAnnotation` 切换为 `AnnotatedElementUtils::getMergedAnnotation` 以支持组合注解。
- **Servlet 注解鉴权拦截器**：仅在 Servlet Web 环境下生效，自动向 `/api/**` 注册 `SaInterceptor`（仅开启方法级注解校验）。
- **下游网关 HMAC 验签过滤器**：仅在 Servlet Web 环境下对 `/api/*` 生效（放行 Knife4j 文档资源），校验网关注入的 `X-Gateway-Timestamp`、`X-Gateway-Nonce` 与 `X-Gateway-Signature`；接入 `epsda-common-redis` 后自动启用基于 Redis 的 Nonce 防重放检查。
- **统一 RBAC 权限读取**：当类路径存在 `RedisService` 时自动注册 `RedisStpInterfaceImpl`，按 `auth:roles:{type}:{id}` 与 `auth:perms:{type}:{id}` 读取缓存；支持业务服务提供 `PermissionFallbackLoader` 实现缓存未命中自动回源。
- **审计操作人提供器**：当类路径存在 `CurrentAuditorProvider` 时自动注入多账号实现，供 `AuditTimeAndAuditorMetaObjectHandler` 自动填充 `createUserId` 与 `updateUserId`。

## 组合鉴权注解

业务微服务控制器可直接使用以下语义化注解，无需重复声明 `type`：

- 管理员体系：`@SaAdminCheckLogin`、`@SaAdminCheckPermission("auth:admin:list")`、`@SaAdminCheckRole("SUPER_ADMIN")`
- 普通用户体系：`@SaUserCheckLogin`、`@SaUserCheckPermission("...")`、`@SaUserCheckRole("USER")`

## 配置属性说明

下游网关 HMAC 验签复用与 `epsda-gateway` 一致的配置前缀 `gateway.hmac`：

```yaml
gateway:
  hmac:
    enabled: ${GATEWAY_HMAC_ENABLED:true}
    secret: ${GATEWAY_HMAC_SECRET}
    expire-millis: 300000
```
