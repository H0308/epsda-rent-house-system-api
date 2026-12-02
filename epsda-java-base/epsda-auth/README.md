# epsda-auth

基于 **Sa-Token 1.42.0 + JWT（Simple 模式）+ 多账号体系 + RBAC + Flyway + MySQL** 的用户认证与权限管理模块。模块按契约与实现拆分为两个子模块：

- `epsda-auth-api`：对外共享枚举、常量、请求 DTO 与响应 VO（供网关或其他业务微服务引入）。
- `epsda-auth-service`：核心认证与 RBAC 管理服务，提供邮箱验证码发信、普通用户注册、多端登录、会话管理以及用户、角色、权限菜单树管理能力。

## 认证与 RBAC 机制

- **多账号体系隔离**：通过 `epsda-common-security` 中的 `StpKit` 维护管理员（`loginType = admin`）与普通用户（`loginType = user`）两套独立的 `StpLogicJwtForSimple`，统一使用请求头 `Authorization: Bearer <JWT>`，两端会话在 Redis 中按 `loginType` 隔离，互不可混用。
- **双层协同鉴权**：
  - 网关层（`epsda-gateway`）通过 `SaReactorFilter` 白名单放行 `/api/auth/**` 及文档路径，对 `/api/admin/**` 校验管理员登录态、对 `/api/app/**` 校验普通用户登录态，随后由 `GatewayHmacFilter` 注入动态签名头并原样直通转发（不使用 `StripPrefix`）。
  - 下游服务层先经 `GatewayHmacVerifyFilter` 校验网关动态签名与防重放 Nonce，再由 `SaInterceptor` 执行方法级组合注解鉴权（`@SaAdminCheckLogin`、`@SaAdminCheckPermission`、`@SaUserCheckLogin` 等）。
- **权限缓存与实时失效**：登录或查询当前资料时将有效角色编码与权限标识写入 Redis（`auth:roles:{type}:{id}`、`auth:perms:{type}:{id}`）；缓存未命中时自动回源数据库并回填。修改账号角色、角色权限或权限节点时实时失效受影响账号缓存；禁用或虚拟删除账号时自动调用对应 `StpLogic.kickout(id)` 强制下线。
- **超级管理员与内置角色**：`SUPER_ADMIN`（管理员超管）默认拥有 `*:*:*` 通配权限与管理端全量启用菜单；`USER`（普通用户）为注册默认角色。两个内置角色受保护，不允许删除、改编码或禁用。

## 读取系统参数

鉴权服务引入 `epsda-system-api`，启动类通过 `@EnableFeignClients(clients = ParamInternalFeignClient.class)` 只扫描系统参数客户端，由 `SystemParamService` 统一读取以下系统参数：

| 参数键 | 用途 | 读取失败时的回退值 |
| :--- | :--- | :--- |
| `sys.site_name` | 验证码邮件与密码重置邮件的主题前缀，格式为「【系统名称】邮件标题」 | `AuthConstants.DEFAULT_SITE_NAME`（`epsda-java-base`） |
| `sys.default_avatar_url` | 注册用户、新建管理员、初始化超管以及后台重置头像时使用的默认头像 | `epsda.auth.default-avatar-url` 配置值 |
| `sys.user_register_enabled` | 普通用户注册开关，为 `false` 时拒绝发送注册验证码（在人机验证前拦截）与提交注册，返回 `A403006` | 视为开放注册（仅参数值明确为 `false` 时关闭） |
| `mail.verify_code_template` | 登录、注册、重置密码三种场景共用的验证码邮件正文模板，必须包含 `{code}` | `AuthConstants.DEFAULT_MAIL_VERIFY_CODE_TEMPLATE` |
| `mail.password_reset_by_admin_template` | 管理员后台重置密码后发送的邮件正文模板，必须包含 `{password}` | `AuthConstants.DEFAULT_MAIL_PASSWORD_RESET_BY_ADMIN_TEMPLATE` |
| `mail.password_reset_by_self_template` | 本人通过验证码重置密码后发送的邮件正文模板，必须包含 `{password}` | `AuthConstants.DEFAULT_MAIL_PASSWORD_RESET_BY_SELF_TEMPLATE` |

参数不存在、参数值为空白，或调用系统服务失败（服务未启动、超时、返回异常）时，统一回退到上表默认值并输出 `warn` 日志，不影响注册、建号与发信流程。邮件模板缺少必需占位符时同样回退到内置默认模板，避免邮件中缺失验证码或新密码。

邮件模板使用 `{变量名}` 占位符，发信时单次扫描替换，未识别的占位符原样保留，不支持表达式。可用变量：`{siteName}` 系统名称（所有模板）；`{scene}` 验证码场景名称、`{code}` 验证码、`{minutes}` 有效分钟数（验证码模板）；`{password}` 新随机密码（重置密码模板）。邮件按纯文本发送，模板中的换行原样保留。每封邮件通过一次批量调用同时读取系统名称与模板。客户端超时在 `spring.cloud.openfeign.client.config.paramInternalFeignClient` 下配置，连接超时 1 秒、读取超时 2 秒。参数值每次使用时实时读取（系统服务侧带两级缓存），在后台修改后最长约 2 分钟生效。

## 数据库与 Flyway 迁移

本模块采用 **Flyway + MySQL 8** 管理表结构与基础种子数据，并在 `bootstrap.yml` 中使用独立历史表 `flyway_schema_history_auth`，兼容开发期多服务共享库与生产期分库部署：

- `src/main/resources/db/migration/V1.0.0__init_auth_schema.sql`：创建 6 张核心表（`tb_auth_admin`、`tb_auth_user`、`tb_auth_role`、`tb_auth_permission`、`tb_auth_account_role`、`tb_auth_role_permission`）。
- `src/main/resources/db/migration/V1.0.1__init_auth_seed_data.sql`：初始化内置角色（`SUPER_ADMIN`、`USER`）、管理端权限菜单树及超管权限关联。
- `src/main/resources/db/migration/V1.0.2__set_default_avatar.sql`：为管理员与普通用户头像列设置默认头像地址、回填历史空头像，并补充 `auth:user:update` 权限节点。
- `src/main/resources/db/migration/V1.0.3__rename_auth_management_menu.sql`：将管理端一级目录的默认名称更新为「用户与权限管理」。
- `src/main/resources/db/migration/V1.0.4__init_oper_log_permissions.sql`：按需初始化「系统管理」目录及操作日志菜单与按钮权限，并授予超级管理员角色。
- `src/main/resources/db/migration/V1.0.5__init_password_reset_permissions.sql`：补充管理员与普通用户重置密码独立权限节点（`auth:admin:reset-password`、`auth:user:reset-password`）并授予超级管理员角色。
- `src/main/resources/db/migration/V1.0.6__init_param_permissions.sql`：在「系统管理」目录下初始化「参数设置」菜单及查询、新增、编辑、删除按钮权限（`system:param:*`），并授予超级管理员角色；菜单图标直接使用 Remix Icon 图标集的 `ri:equalizer-line`。
- `src/main/resources/db/migration/V1.0.7__update_menu_icons_to_remix.sql`：将「用户与权限管理」「系统管理」目录及其下管理员、普通用户、角色、权限菜单、操作日志菜单的图标统一改为 `ri:` 完整名称。
- `src/main/resources/db/migration/V1.0.8__remove_avatar_column_default.sql`：将 `tb_auth_admin`、`tb_auth_user` 的 `avatar` 列默认值从默认头像地址恢复为空串，默认头像统一由系统参数 `sys.default_avatar_url` 在新建账号时显式写入，已有头像数据不变。

数据表与 MyBatis Plus 约定如下：

- 所有表前缀、主键策略、逻辑删除字段与删除值均在 `bootstrap.yml` 中通过 `mybatis-plus.global-config.db-config` 全局配置（`table-prefix: tb_`、`id-type: assign_id`、`logic-delete-field: deleted`、`logic-delete-value: id`、`logic-not-delete-value: 0`），实体类无需写 `@TableName` 或 `tb_` 前缀即可自动映射；若后续个别实体需显式标注 `@TableName`，加上 `keepGlobalPrefix = true` 即可继续保留全局 `tb_` 前缀。
- 删除统一为虚拟删除：未删除时 `deleted = 0`，删除时自动置为主键 `id`，配合联合唯一索引（如 `uk_email_deleted`）确保删除后重建或重复绑定角色不发生唯一键冲突。
- 审计字段由 `BaseAuditEntity` 与 `AuditTimeAndAuditorMetaObjectHandler` 统一维护（`create_time`、`create_user_id`、`update_time`、`update_user_id`）。
- 初始超级管理员不硬编码在 SQL 中，由 `SuperAdminInitRunner` 在启动时自动检测：仅当数据库中尚无绑定 `SUPER_ADMIN` 的有效管理员时，读取 `.env` 中的初始超管配置幂等创建并绑定角色；库中已有超管时自动跳过，无需维护开关。

## 环境与配置说明

### `.env` 环境变量

参考工程根目录的 `.env.template`，启动 `epsda-auth-service` 前需确认 `.env` 中已配置以下变量（IDEA 启动时请将 Working directory 指向 `.env` 所在的 `epsda-java-base` 目录）：

| 变量名 | 说明 | 默认值 / 备注 |
| :--- | :--- | :--- |
| `DATABASE_HOST` / `DATABASE_PORT` / `DATABASE_NAME` | MySQL 连接地址与库名 | `127.0.0.1` / `3306` / `epsda_base` |
| `DATABASE_USERNAME` / `DATABASE_PASSWORD` | MySQL 账号与密码 | 必填 |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` / `REDIS_DATABASE` | Redis 连接配置 | `127.0.0.1` / `6379` / 空 / `0` |
| `RABBITMQ_HOST` / `RABBITMQ_USERNAME` / `RABBITMQ_PASSWORD` / `RABBITMQ_VIRTUAL_HOST` | RabbitMQ 连接（用于异步发信） | 本地默认 `/` |
| `SPRING_MAIL_USERNAME` / `SPRING_MAIL_PASSWORD` | QQ 邮箱发件账号与 SMTP 授权码 | 发送邮箱验证码必填 |
| `ALIYUN_OSS_ENDPOINT` / `ALIYUN_OSS_ACCESS_KEY_ID` / `ALIYUN_OSS_ACCESS_KEY_SECRET` / `ALIYUN_OSS_ACCESS_BUCKET_NAME` | 阿里云 OSS 连接地址、密钥与 Bucket 名称 | 上传头像必填 |
| `JWT_SECRET` | Sa-Token JWT Simple 签名密钥 | 必填，须与网关一致 |
| `GATEWAY_HMAC_ENABLED` / `GATEWAY_HMAC_SECRET` | 网关 HMAC 签名校验开关与共享密钥 | 默认开启，密钥须与网关一致 |
| `INIT_ADMIN_EMAIL` / `INIT_ADMIN_USERNAME` / `INIT_ADMIN_PASSWORD` / `INIT_ADMIN_NICKNAME` | 空库首次启动自动初始化超管账号 | 库中已有超管后可清空密码 |
| `AUTH_CAPTCHA_ENABLED` | 人机行为验证码总开关 | 默认 `true` |

### 业务安全策略配置（`epsda.auth`）

对应配置属性类 `org.epsda.auth.service.config.AuthServiceProperties`。以下配置在配置文件中省略时自动使用 `AuthConstants` 常量默认值，显式配置时直接覆写：

| 配置项 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `epsda.auth.verify-code-expire-seconds` | `300` | 邮箱验证码有效期（秒） |
| `epsda.auth.verify-code-cooldown-seconds` | `60` | 同邮箱同场景发送冷却时长（秒） |
| `epsda.auth.verify-code-daily-limit` | `20` | 单邮箱单日发送验证码上限 |
| `epsda.auth.verify-code-max-attempts` | `5` | 单个验证码最大允许输错次数（达到即作废） |
| `epsda.auth.password-max-fail-count` | `5` | 密码连续输错锁定阈值 |
| `epsda.auth.password-lock-seconds` | `900` | 密码连续错误锁定时间（秒） |
| `epsda.auth.permission-cache-ttl-seconds` | `7200` | Redis 中账号角色与权限集合缓存有效期（秒） |
| `epsda.auth.default-avatar-url` | `https://epsda-java-base-bucket.oss-cn-hangzhou.aliyuncs.com/default_avatar.png` | 默认头像地址的回退值：系统参数 `sys.default_avatar_url` 未配置或读取失败时使用 |
| `epsda.auth.avatar-max-size-bytes` | `5242880` | 头像单文件允许上传的最大字节数（默认 5 MB） |
| `epsda.auth.random-password-length` | `12` | 重置密码时生成的随机密码长度（大写字母 + 小写字母 + 数字） |
| `epsda.auth.password-reset-cooldown-seconds` | `60` | 后台重置同一账号密码的防抖冷却时长（秒） |
| `epsda.auth.captcha.enabled` | `true` | 人机行为验证码总开关 |
| `epsda.auth.captcha.admin-login-mode` | `ALWAYS` | 管理员密码登录验证模式（`ALWAYS` / `RISK_BASED` / `DISABLED`） |
| `epsda.auth.captcha.user-login-mode` | `RISK_BASED` | 普通用户密码登录验证模式（`ALWAYS` / `RISK_BASED` / `DISABLED`） |
| `epsda.auth.captcha.send-email-code-mode` | `ALWAYS` | 发送邮箱验证码场景验证模式 |
| `epsda.auth.captcha.email-code-login-required` | `false` | 邮箱验证码登录提交步骤是否要求二次人机验证 |
| `epsda.auth.captcha.challenge-expire-seconds` | `120` | 滑块挑战有效期（秒） |
| `epsda.auth.captcha.ticket-expire-seconds` | `120` | 一次性 `captchaToken` 票据有效期（秒） |
| `epsda.auth.captcha.challenge-rate-window-seconds` | `60` | 滑块挑战接口单 IP 限流时间窗口（秒） |
| `epsda.auth.captcha.challenge-rate-limit` | `30` | 滑块挑战接口单 IP 窗口内最大请求次数 |
| `epsda.auth.captcha.user-risk-fail-threshold` | `2` | 普通用户账号连续密码失败触发阶梯人机验证阈值 |
| `epsda.auth.captcha.ip-risk-fail-threshold` | `5` | 同源 IP 连续密码失败触发阶梯人机验证阈值 |
| `epsda.auth.captcha.ip-risk-window-seconds` | `900` | 同源 IP 密码失败风险计数窗口（秒） |
| `epsda.auth.captcha.slider-tolerant` | `0.025` | 滑动拼图缺口校验容错比例 |
| `epsda.auth.captcha.custom-background-pattern` | `classpath*:captcha/slider/*.{jpg,jpeg,png}` | 自定义滑块背景图扫描路径（未配置时自动使用内置程序化风景底图） |
| `epsda.auth.init-admin.*` | 见上表 | 初始超级管理员自动检测初始化参数 |

## 接口清单

所有接口路径均以 `/api` 开头，响应体统一封装为 `ResultWrapper<T>`，分页列表统一封装为 `ResultWrapper<PageResult<T>>`，雪花主键 ID 统一以字符串返回。

### 公开认证接口（`/api/auth`，无需登录）

| 方法 | 路径 | 说明 | 核心规则 |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/captcha/policy` | 查询人机安全验证策略 | 按场景与邮箱/IP 风险状态返回是否必验 |
| `POST` | `/api/auth/captcha/challenge` | 获取滑动拼图挑战 | 返回带缺口背景图与滑块图 Base64，内置单 IP 频控 |
| `POST` | `/api/auth/captcha/verify` | 核验滑动行为轨迹 | 校验位置与轨迹，通过后签发一次性 `captchaToken` |
| `POST` | `/api/auth/email/code` | 发送邮箱验证码 | 区分 `accountType`（`ADMIN`/`USER`）与 `scene`（`LOGIN`/`REGISTER`/`RESET_PASSWORD`）；管理员仅支持 `LOGIN` 场景；按策略校验 `captchaToken` |
| `POST` | `/api/auth/user/register` | 普通用户注册 | 强制同时校验邮箱唯一性、注册验证码与非空密码（8-64 位），成功后绑定默认 `USER` 角色 |
| `POST` | `/api/auth/admin/login` | 管理员登录 | 通过 `loginMethod` 支持 `PASSWORD` 与 `EMAIL_CODE`，签发管理员 JWT；密码登录按策略校验 `captchaToken` |
| `POST` | `/api/auth/user/login` | 普通用户登录 | 通过 `loginMethod` 支持 `PASSWORD` 与 `EMAIL_CODE`（仅限已注册启用账号），签发普通用户 JWT；密码登录按策略校验 `captchaToken` |
| `POST` | `/api/auth/user/password/reset` | 普通用户重置密码 | 校验 `RESET_PASSWORD` 邮箱验证码后生成 12 位随机字母与数字密码并发送至邮箱，同时清除登录锁定并强制下线 |

### 当前会话接口

| 方法 | 路径 | 鉴权要求 | 说明 |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/admin/auth/logout` | `@SaAdminCheckLogin` | 管理员退出登录 |
| `GET` | `/api/admin/auth/me` | `@SaAdminCheckLogin` | 获取当前管理员资料、角色、权限码与可见菜单树 |
| `PUT` | `/api/admin/auth/password` | `@SaAdminCheckLogin` | 当前管理员校验原密码并修改密码 |
| `POST` | `/api/admin/auth/avatar` | `@SaAdminCheckLogin` | 当前管理员上传并修改头像（`multipart/form-data`，字段 `file`，最大 5 MB） |
| `POST` | `/api/app/auth/logout` | `@SaUserCheckLogin` | 普通用户退出登录 |
| `GET` | `/api/app/auth/me` | `@SaUserCheckLogin` | 获取当前普通用户资料、角色与权限码 |
| `PUT` | `/api/app/auth/password` | `@SaUserCheckLogin` | 当前普通用户校验原密码并修改密码 |
| `POST` | `/api/app/auth/avatar` | `@SaUserCheckLogin` | 当前普通用户上传并修改头像（`multipart/form-data`，字段 `file`，最大 5 MB） |

### 管理员账号管理（`/api/admin/auth/admins`）

| 方法 | 路径 | 所需权限标识 | 说明 |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/admin/auth/admins/page` | `auth:admin:list` | 分页查询管理员列表（支持邮箱/用户名/昵称右模糊与状态过滤） |
| `POST` | `/api/admin/auth/admins/create` | `auth:admin:create` | 新增管理员账号并可选分配初始角色（默认初始化系统头像） |
| `PUT` | `/api/admin/auth/admins/{id}` | `auth:admin:update` | 更新管理员昵称 |
| `PUT` | `/api/admin/auth/admins/{id}/avatar/reset` | `auth:admin:update` | 将管理员头像重置为系统默认头像（受垂直越权保护） |
| `PUT` | `/api/admin/auth/admins/{id}/password/reset` | `auth:admin:reset-password` | 重置管理员密码为随机字母+数字组合并发邮件（禁止重置自己、受垂直越权保护，重置后清除锁定并踢人下线） |
| `PUT` | `/api/admin/auth/admins/{id}/status` | `auth:admin:status` | 启用或禁用管理员（禁止禁用自己；禁用即踢人下线） |
| `DELETE` | `/api/admin/auth/admins/{id}` | `auth:admin:delete` | 虚拟删除管理员及角色绑定（禁止删除自己；同步踢人下线） |
| `PUT` | `/api/admin/auth/admins/{id}/roles` | `auth:admin:role` | 全量覆盖分配管理员角色并实时清理缓存 |

### 普通用户管理（`/api/admin/auth/users`）

| 方法 | 路径 | 所需权限标识 | 说明 |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/admin/auth/users/page` | `auth:user:list` | 分页查询普通用户列表 |
| `PUT` | `/api/admin/auth/users/{id}/avatar/reset` | `auth:user:update` | 将普通用户头像重置为系统默认头像 |
| `PUT` | `/api/admin/auth/users/{id}/password/reset` | `auth:user:reset-password` | 重置普通用户密码为随机字母+数字组合并发邮件（重置后清除锁定并踢人下线） |
| `PUT` | `/api/admin/auth/users/{id}/status` | `auth:user:status` | 启用或禁用普通用户（禁用即踢人下线） |
| `DELETE` | `/api/admin/auth/users/{id}` | `auth:user:delete` | 虚拟删除普通用户及角色绑定并踢人下线 |
| `PUT` | `/api/admin/auth/users/{id}/roles` | `auth:user:role` | 全量覆盖分配普通用户角色并实时清理缓存 |

### 角色管理（`/api/admin/auth/roles`）

| 方法 | 路径 | 所需权限标识 | 说明 |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/admin/auth/roles/list` | `auth:role:list` | 查询角色列表（可按 `accountType` 过滤） |
| `POST` | `/api/admin/auth/roles/create` | `auth:role:create` | 新增角色 |
| `PUT` | `/api/admin/auth/roles/{id}` | `auth:role:update` | 编辑角色（内置角色受保护）并清理关联账号缓存 |
| `DELETE` | `/api/admin/auth/roles/{id}` | `auth:role:delete` | 虚拟删除角色及关联关系并清理关联账号缓存 |
| `PUT` | `/api/admin/auth/roles/{id}/permissions` | `auth:role:perm` | 全量覆盖分配角色权限并清理关联账号缓存 |

### 权限与菜单管理（`/api/admin/auth/permissions`）

| 方法 | 路径 | 所需权限标识 | 说明 |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/admin/auth/permissions/tree` | `auth:perm:list` | 查询权限与菜单树（可按 `accountType` 过滤） |
| `POST` | `/api/admin/auth/permissions/create` | `auth:perm:create` | 新增目录、菜单或按钮/接口权限节点 |
| `PUT` | `/api/admin/auth/permissions/{id}` | `auth:perm:update` | 编辑权限节点并清理受影响账号缓存 |
| `DELETE` | `/api/admin/auth/permissions/{id}` | `auth:perm:delete` | 虚拟删除权限节点（存在子节点时拒绝删除） |

## 接口文档与本地调试

服务默认监听 `8082` 端口（可通过 `AUTH_SERVICE_PORT` 覆盖），已接入 `epsda-common-swagger`：

- Knife4j 在线文档：`http://127.0.0.1:8082/doc.html`
- OpenAPI 3 JSON：`http://127.0.0.1:8082/v3/api-docs`

使用在线文档直连 `epsda-auth-service` 调试时，若未经过网关转发，请先将本地 `.env` 中的 `GATEWAY_HMAC_ENABLED` 设为 `false`；调用需登录的接口前，在 Knife4j 全局参数或 Authorize 面板的 `Authorization` 请求头填入 `Bearer <登录接口返回的tokenValue>`。

## 常见鉴权业务错误码

所有业务异常由 `ServletExceptionHandler` 按错误码内置的 HTTP 状态码统一返回：

| 错误码 | HTTP 状态 | 含义 |
| :--- | :--- | :--- |
| `A400001` | `400` | 验证码错误或已过期 |
| `A400002` | `400` | 修改密码时原密码错误 |
| `A400003` | `400` | 头像文件格式不受支持（仅支持常见图片格式） |
| `A400004` | `400` | 人机安全验证失败或已过期 |
| `A413000` | `413` | 上传头像文件大小超出 5 MB 限制 |
| `A428001` | `428` | 需要先完成人机安全验证 |
| `A401000` | `401` | 未登录或令牌失效 |
| `A401001` | `401` | 邮箱或密码错误 |
| `A403000` | `403` | 无权执行此操作（缺少角色或权限） |
| `A403001` | `403` | 账号已被禁用 |
| `A403002` | `403` | 下游网关 HMAC 动态签名或防重放校验失败 |
| `A403003` | `403` | 系统内置角色受保护 |
| `A403004` | `403` | 不允许对当前登录账号执行禁用、删除或改角色 |
| `A403005` | `403` | 触发垂直越权保护（无权操作更高权限目标或分配超出自身范围的权限） |
| `A403006` | `403` | 普通用户注册已关闭（系统参数 `sys.user_register_enabled` 为 `false`） |
| `A404001` / `A404002` / `A404003` | `404` | 账号 / 角色 / 权限不存在 |
| `A409001` - `A409005` | `409` | 邮箱、用户名、角色编码、权限标识冲突，或权限下存在子节点 |
| `A429001` / `A429002` / `A429003` / `A429004` / `A429005` | `429` | 验证码冷却中 / 超过单日发送上限 / 密码连续输错触发临时锁定 / 后台密码重置过于频繁 / 安全验证请求过于频繁 |
