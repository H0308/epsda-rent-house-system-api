# epsda-gateway

基于 Spring Cloud Gateway（WebFlux 响应式）、Nacos 服务发现与 Sa-Token Reactor（JWT Simple 模式）构建的统一入口网关服务，默认监听端口 `8081`。本模块承担全站流量统一入口路由转发、最高优先级 CORS 跨域处理、多账号体系前置登录态校验、HMAC 动态签名防绕过以及 WebFlux 全局异常统一包装。

## 过滤器链与请求处理流程

网关按过滤器优先级依次执行以下核心组件：

- **`GatewayCorsConfig`（`CorsWebFilter`，`@Order(Ordered.HIGHEST_PRECEDENCE)`）**：受 `gateway.cors.enabled` 控制（默认开启），以最高优先级执行，确保 `OPTIONS` 预检请求以及网关直接拦截返回的 `401`、`403` 响应均正确携带跨域响应头。
- **`GatewaySaTokenConfig`（`SaReactorFilter`，`@Order(GatewayConstants.AUTH_FILTER_ORDER)` 即 `-100`）**：启动时调用 `StpKit.registerAll()` 注册多账号体系，统一拦截 `/api/**` 并排除 `gateway.auth.white-list` 白名单路径；放行 `OPTIONS` 预检请求；对 `/api/admin/**` 执行 `StpKit.ADMIN.checkLogin()`，对 `/api/app/**` 执行 `StpKit.USER.checkLogin()`；对落入 `/api/**` 但既未归属已知账号体系前缀又不在白名单中的请求默认拒绝（抛出 `NotPermissionException` 并返回 `403`）。鉴权失败统一输出 `ResultWrapper<Void>` JSON 与对应 HTTP 状态码。
- **`GatewayHmacFilter`（`GlobalFilter`，顺序 `GatewayConstants.FILTER_ORDER` 即 `500`）**：在 `gateway.hmac.enabled` 为 `true` 时，使用 `HmacSignUtil` 对 `timestamp + "\n" + nonce + "\n" + method + "\n" + path` 计算 HMAC-SHA256 签名，向下游注入 `X-Gateway-Timestamp`、`X-Gateway-Nonce` 与 `X-Gateway-Signature` 三个请求头（若开启开关但未配置有效密钥则直接返回错误）；当开关关闭时，主动清除外部请求可能伪造的这三个签名头后再放行。
- **`GatewayExceptionHandler`（`ErrorWebExceptionHandler`，`@Order(-1)`）**：兜底捕获 WebFlux 路由与网关层异常，若实现 `ErrorResponse` 则保留其状态码与响应头，否则返回 `500`，并按 `ResultCode.forErrorStatus(status)` 封装统一 `ResultWrapper<Void>` JSON 响应。

## 路由约定与现有路由

- **原样透传路径**：网关转发至下游微服务时**不使用 `StripPrefix`**，原样保留 `/api/...` 请求路径，确保网关 HMAC 签名路径、下游服务 `request.getRequestURI()` 与 Knife4j 直连调试路径三者完全一致。
- **内外物理隔离**：严禁在网关配置 `/internal/**` 路由，所有跨服务 OpenFeign 内部接口仅在服务间内网直连调用。

当前 `bootstrap.yml` 已配置的路由如下：

| 路由 ID | 目标服务 URI | 匹配路径（`Path`） |
| :--- | :--- | :--- |
| `epsda-auth-service` | `lb://epsda-auth-service` | `/api/auth/**, /api/admin/auth/**, /api/app/auth/**` |
| `epsda-system-service` | `lb://epsda-system-service` | `/api/admin/system/**, /api/public/system/**` |

## 配置属性说明

三个配置属性类均标注 `@RefreshScope`，支持动态配置刷新：

### 跨域配置（`GatewayCorsProperties`，前缀 `gateway.cors`）

| 配置项 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `gateway.cors.enabled` | `true` | 是否开启网关全局跨域过滤器 |
| `gateway.cors.allowed-origin-patterns` | `["*"]` | 允许跨域的来源匹配模式（生产环境建议配置具体前端域名） |
| `gateway.cors.allowed-methods` | `GET, POST, PUT, DELETE, PATCH, OPTIONS` | 允许跨域的 HTTP 方法列表 |
| `gateway.cors.allowed-headers` | `["*"]` | 允许前端携带的请求头列表 |
| `gateway.cors.exposed-headers` | `["Authorization"]` | 允许前端读取的响应头列表 |
| `gateway.cors.allow-credentials` | `true` | 是否允许携带凭证 |
| `gateway.cors.max-age` | `3600` | 预检请求缓存时间（秒） |

### 鉴权白名单配置（`GatewayAuthProperties`，前缀 `gateway.auth`）

| 配置项 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `gateway.auth.white-list` | `/api/auth/**`、`/api/public/**` 与 Swagger 文档相关路径 | 无需登录即可放行的路径集合（`bootstrap.yml` 中显式补充了 `/doc.html`、`/v3/api-docs/**`、`/webjars/**`、`/swagger-resources/**`、`/favicon.ico`） |

### 动态签名配置（`GatewayHmacProperties`，前缀 `gateway.hmac`）

| 配置项 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `gateway.hmac.enabled` | `${GATEWAY_HMAC_ENABLED:true}` | 是否开启网关 HMAC 动态签名 |
| `gateway.hmac.secret` | `${GATEWAY_HMAC_SECRET}` | 网关与下游微服务共享的 HMAC 签名密钥 |
| `gateway.hmac.expire-millis` | `300000` | 签名有效期（毫秒，默认 5 分钟） |

### 关联环境变量（`.env`）

启动 `epsda-gateway` 前需在工程根目录 `.env` 中配置 `NACOS_HOST`、`NACOS_USERNAME`、`NACOS_PASSWORD`、`NACOS_NAMESPACE`、`REDIS_HOST`、`REDIS_PORT`、`REDIS_PASSWORD`、`REDIS_DATABASE`、`JWT_SECRET`、`GATEWAY_HMAC_ENABLED` 与 `GATEWAY_HMAC_SECRET`。其中 `sa-token` 各项配置与 `JWT_SECRET`、`GATEWAY_HMAC_SECRET` 必须与所有下游业务微服务保持完全一致。

## 扩展新业务服务

接入新的业务微服务时，在 `spring.cloud.gateway.server.webflux.routes` 下新增对应路由即可（注意保持原样转发，不加 `StripPrefix`）；若新服务包含免登录公开接口，需将对应路径补充至 `gateway.auth.white-list`，且严禁将 `/internal/**` 内部接口暴露至网关路由。
