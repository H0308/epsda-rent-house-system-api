# AGENTS.md

本文档是 `epsda-java-base-backend` 后端仓库的 AI 协作与项目级开发规范，作为《阿里巴巴 Java 开发手册（黄山版）》的补充约束，适用于所有新增公共模块与业务微服务的开发、修改、联调与代码审查。通用 Java 编码、集合、并发与 SQL 基础条款继续遵循阿里巴巴 Java 开发手册，本文不再重复。

## 技术栈与操作红线

- **核心栈**：Java 17、Spring Boot 3.5.13、Spring Cloud 2025.0.0、Spring Cloud Alibaba 2025.0.0.0（Nacos 3.x）、MyBatis Plus 3.5.14、MapStruct 1.6.3、Lombok 1.18.46、Knife4j 5.2.2、Sa-Token 1.42.0、Redisson 3.52.0、阿里云 OSS SDK 3.18.5、天爱行为验证码 1.5.6、`springboot3-dotenv`。
- **构建与预览限制**：未经用户明确授权，严禁自行执行 Maven 构建、编译、测试或启动预览。Maven 命令行编译与 IDEA Build 交叉使用会影响 MapStruct 注解处理器生成代码，语法与编译验证统一由开发者本地触发并反馈；严禁修改 `target/` 构建产物目录。
- **Git 与高危操作限制**：未经用户明确授权，严禁自行执行 `git commit`、`git push` 或创建/使用 git worktree；删除文件、批量覆盖等高危操作前必须先与用户确认。
- **文件编码与格式**：统一使用 UTF-8 编码，保留文件原有换行符，避免无关的整文件重写。

## 工程结构与依赖管理

### 模块划分与聚合结构

- 根工程 `epsda-java-base/pom.xml` 作为统一父 POM（`<packaging>pom</packaging>`），顶层只聚合一级容器模块（`epsda-gateway`、`epsda-common`、`epsda-auth`、`epsda-system` 及后续业务模块），避免将孙子模块平铺在根 POM 中。
- 公共基础设施模块统一放在 `epsda-common/` 下，按职责单点解耦（`core`、`domain`、`mybatis-plus`、`biz-exception`、`redis`、`cache`、`rabbitmq`、`mail`、`aliyunoss`、`swagger`、`security`、`operlog`、`idempotent`）。
- 业务微服务统一采用聚合父 POM（`<packaging>pom</packaging>`）+ 双子模块结构：
  - `epsda-<biz>-api`：对外共享契约层，存放常量、枚举、请求 DTO、响应 VO、MQ 事件 DTO、交换机/路由键常量以及按 OpenFeign 抽取模式暴露的内部只读/调用 `@FeignClient` 接口；不引入 Web Server 与数据库连接依赖；文档注解依赖按 `<optional>true</optional>` 声明，避免污染无 Swagger 的调用方；涉及 OpenFeign 抽取时可在 API 模块引入 `spring-cloud-starter-openfeign` 与 `spring-web` 注解依赖（版本由 BOM 托管），`@FeignClient` 接口类上不标注 `@RequestMapping`。
  - `epsda-<biz>-service`：业务实现层，承载启动类、配置、实体、Mapper/XML、MapStruct 转换器、Service 接口与实现、领域守卫、启动初始化器、Controller（含实现 `@FeignClient` 接口的内部控制器）与 Flyway 迁移脚本。服务提供方本身无对外 Feign 调用时不标注 `@EnableFeignClients`；需要调用其他微服务时，在消费方启动类仅显式扫描目标服务的 `clients` 或 `basePackages`，严禁扫描自身 Feign 包以免与内部控制器产生 Bean 冲突。
- 每个独立模块（包括公共模块和业务聚合模块）均应维护一份 `README.md`，写清模块定位、依赖引入、配置属性表、核心接口或使用约束。

### 依赖与版本托管

- 所有第三方依赖与内部模块版本统一在根 `pom.xml` 的 `<properties>` 与 `<dependencyManagement>` 中声明；子模块引入依赖一律**不写 `<version>`**。
- 已由 `spring-boot-starter-parent`、Spring Cloud BOM 或 Spring Cloud Alibaba BOM 托管版本的组件（如 `spring-cloud-starter-openfeign`、`spring-web`、`mysql-connector-j`、`flyway-core`、`flyway-mysql`、`spring-security-crypto`、`commons-pool2`）直接引用，不重复声明版本号。
- 可能同时被 Servlet 微服务与 WebFlux 网关引入的公共模块（如 `epsda-common-security`），必须将 Servlet、WebMvc、Redis、MyBatis Plus 等非核心依赖声明为 `<optional>true</optional>`，并在自动装配类中按静态内部 `@Configuration(proxyBeanMethods = false)` 配合 `@ConditionalOnWebApplication`、`@ConditionalOnClass` 做类路径隔离，防止在 WebFlux 网关触发类加载异常。

### 公共模块自动装配约定

- 统一使用 Spring Boot 3 的 `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` 注册自动装配类，不再使用旧版 `spring.factories`。
- 公共模块配置属性前缀统一为 `epsda.<module>`，并提供总开关 `enabled`（默认行为在各模块 README 中明确），所有默认 Bean 均标注 `@ConditionalOnMissingBean` 以便业务服务按需覆写退让。

## 编码与分层规范

### 文件头注释与 SQL 元数据

- 新增 Java 文件统一保留标准类头注释，注明 `Description`、`Author`、`Date`、`Time`、`Package Name` 与 `Project Name`。
- 所有 Flyway SQL 脚本顶部必须包含统一元数据块注释：

```sql
/*
 * Description: 脚本变更说明
 * Author: EPSDA
 * Date: YYYY/MM/DD
 * Time: HH:mm
 * Project Name: epsda-java-base
 */
```

### 零魔法值与配置覆写机制

- 业务代码严禁散落硬编码字面量：状态码、账号体系标识、路径前缀、权限标识、Redis Key 前缀与分隔符、默认 TTL、限流与锁定阈值、分页边界、校验长度、默认资源地址、文件大小上限、OSS 目录前缀、通配符字符、批量删除 SQL 片段等，必须统一收敛至对应模块的常量类或枚举。
- 可运营调整的策略参数（如验证码有效期、冷却时间、锁定次数、缓存 TTL、默认头像地址、上传大小上限）使用 `@ConfigurationProperties` 绑定，并以常量作为属性初始默认值：配置文件未显式填写时自动使用常量，填写后按 Spring 外部化配置优先级自动覆写。字符串型占位符若通过环境变量注入（如 `${VAR:默认值}`），必须注意为空时的回退行为，防止空串覆盖 Java 默认值。

### 分层与组件选型

- **Service 层**：业务服务统一采用 `service.XxxService` 接口 + `service.impl.XxxServiceImpl` 实现类分离，控制器及服务间均面向接口注入。纯内部领域守卫（如 `AdminPrivilegeGuard`）或启动初始化器（如 `SuperAdminInitRunner`）归入独立语义包（`security`、`runner`）。
- **启动类**：在 Spring Cloud 2025.0.0 + Nacos 3.x 下服务发现自动生效，业务服务启动类**不添加**冗余的 `@EnableDiscoveryClient`。
- **对象转换**：统一使用 MapStruct 并在转换器上声明 `@Mapper(config = MapStructConfig.class)`，复用 `epsda-common-core` 的构造器注入、Spring 组件模型及空集合兜底策略。
- **JSON 序列化**：公共基础设施与工具类统一通过 `JsonUtil.copyObjectMapper()` 获取独立 `ObjectMapper` 副本，保持统一日期格式（`yyyy-MM-dd HH:mm:ss`）、忽略未知属性与无 `@class` 序列化，禁止直接暴露或修改全局共享 `ObjectMapper`。
- **密码加密**：统一使用 `org.springframework.security:spring-security-crypto` 的 `BCryptPasswordEncoder`（以 `PasswordEncoder` Bean 注入），严禁使用 Sa-Token 已废弃的 `cn.dev33.satoken.secure.BCrypt`。
- **Lombok**：DTO、VO、配置属性类及实体基类（如 `BaseAuditEntity`）均使用 Lombok 简化样板代码；继承 `BaseAuditEntity` 的实体类配合 `@EqualsAndHashCode(callSuper = true)`。

## 接口、响应与 Swagger 文档规范

### 路径前缀与路由约定

- 所有经网关对外暴露的 HTTP 接口路径必须统一以 `/api` 开头，并按访问端严格分域：
  - 公开免登录接口：`/api/auth/**`（或显式登记到网关 `gateway.auth.white-list` 的路径）。
  - 公开免登录只读配置接口：`/api/public/<biz>/**`（如前端登录前即需读取的系统名称），只允许返回代码中白名单登记的非敏感数据，严禁提供写操作。
  - 管理员端接口：`/api/admin/<biz>/**`。
  - 普通用户端接口：`/api/app/<biz>/**`。
- 微服务间 OpenFeign 内部调用接口统一使用 `/internal/<biz>/**` 前缀，**严禁在网关配置 `/internal/**` 路由**，也不纳入业务服务 `springdoc.paths-to-match: /api/**` 的对外接口文档扫描；借助 `GatewayHmacVerifyFilter` 与 `SaInterceptor` 仅拦截 `/api/**` 的边界实现内外物理隔离。
- 网关路由配置转发至下游业务服务时**不使用 `StripPrefix`**，原样保留 `/api/...` 路径，确保网关 HMAC 签名路径、下游 `request.getRequestURI()` 与 Knife4j 直连调试路径三者完全一致。
- **禁止缺省方法级路径映射**：所有 Controller 方法必须显式声明具体路径（例如 `@GetMapping("/page")`、`@GetMapping("/list")`、`@PostMapping("/create")`、`@PutMapping("/{id}")`、`@DeleteMapping("/{id}")`），不允许无路径参数的裸 `@GetMapping` / `@PostMapping`。

### 统一响应、参数与文件上传边界

- 所有接口返回值统一包装为 `ResultWrapper<T>`，分页结果统一包装为 `ResultWrapper<PageResult<T>>`，禁止裸返回业务对象或集合。
- 请求入参与响应出参必须使用独立的 DTO 与 VO，严禁在 Controller 中直接接收或返回数据库 Entity，防止字段注入提权或泄露敏感列（如密码哈希）。
- 64 位雪花主键 ID 及关联 ID 返回前端时，VO 中统一标注 `@JsonFormat(shape = JsonFormat.Shape.STRING)`（或新建接口直接返回 `ResultWrapper<String>`），避免 JavaScript 数值精度丢失。
- 头像等文件上传场景由前端以 `multipart/form-data`（`@RequestPart("file") MultipartFile`）提交文件至后端，后端校验非空、体积上限与扩展名/MIME 类型（`FileTypeCheckUtil`）后再经 `OssFileUtil` 写入阿里云 OSS 并落库，不直接接收前端传入的外部文件地址；远程 OSS 上传等网络 I/O 不放入长数据库事务。

### Knife4j / OpenAPI 3 注解规范

- 业务微服务引入 `epsda-common-swagger`，在配置中显式指定 `springdoc.packages-to-scan` 与 `springdoc.paths-to-match: /api/**`，并按 README 模板配置 `knife4j` 与 `epsda.swagger`。
- Controller 类必须标注 `@Tag`，接口方法标注 `@Operation`，DTO 与 VO 字段标注 `@Schema`（含必填说明 `requiredMode` 与示例值），文件上传参数标注 `@Parameter` 并在映射中声明 `consumes = MediaType.MULTIPART_FORM_DATA_VALUE`。
- 因 `SwaggerAutoConfiguration` 默认启用了全局 `Authorization` 安全头方案，所有无需登录的公开 Controller 或方法必须标注空的 `@SecurityRequirements` 取消全局鉴权锁标记。

## 异常体系与错误码规范

### 错误码编码规则

统一在 `org.epsda.common.domain.enums.ResultCode` 中维护接口响应码：

- 成功码固定为 `00000`。
- 错误码采用 7 位编码：`来源标识（A 请求错误 / B 系统错误）+ 3 位 HTTP 状态码 + 3 位细分业务码`。
- 末尾 `000` 为对应 HTTP 状态下的通用错误码，`001` 起为细分业务码，各业务模块按百位分段编码避免撞码（如 `auth` 使用 `001-099`，`dict` 使用 `101-199`，`oper_log` 使用 `201-299`）；`ResultCode.httpStatusValue()` 会自动解析中间 3 位作为响应 HTTP 状态码写入响应头。

### 模块专属异常继承

- 业务模块禁止直接 `throw new BusinessException(...)`，应在 `epsda-common-biz-exception` 下新建继承自 `BusinessException` 的模块专属异常（例如 `AuthException`、`SystemException`、`IdempotentException`），统一接收 `ResultCode` 枚举。
- 所有继承自 `BusinessException` 的异常均由 `ServletExceptionHandler` 自动捕获并输出统一 JSON 与对应 HTTP 状态码；第三方基础设施异常（如 `OssException`）与业务异常解耦，客户端输入类校验错误由业务层捕获转译为 `4xx` 业务异常，服务端故障由全局异常处理器兜底返回 `500` 且不泄露内部实现细节。

## 数据库、Flyway 与 MyBatis Plus 规范

### 命名与 Flyway 迁移规范

- 所有业务表名统一以 `tb_` 开头（如 `tb_auth_admin`、`tb_auth_role`），使用 InnoDB 与 `utf8mb4` 字符集，不使用数据库物理外键、级联或存储过程。
- 迁移脚本存放于各服务 `src/main/resources/db/migration/`，遵循 `V<major>.<minor>.<patch>__<snake_case_desc>.sql`（双下划线分隔）并携带标准文件头元数据；已落库的历史迁移脚本禁止回头修改，表结构或默认数据变更一律新增增量版本脚本，防止 Flyway 校验和冲突。
- 每个业务服务必须配置独立的 Flyway 历史表名（`spring.flyway.table: flyway_schema_history_<biz>`），兼顾开发期共享库与生产期独立库两种部署模式。
- 严禁在 SQL 脚本中硬编码生产密码或密钥；初始超管等敏感种子账号应由服务启动 `ApplicationRunner` 自动检测库中缺失后再从 `.env` 幂等初始化，避免人为维护初始化开关。

### MyBatis Plus 配置优先于注解原则

凡是可通过 `mybatis-plus.global-config.db-config` 全局配置的项，一律写在 YAML 配置中，**不在实体类硬编码注解**：

```yaml
mybatis-plus:
  mapper-locations: classpath*:/mapper/**/*.xml
  configuration:
    map-underscore-to-camel-case: true
  global-config:
    db-config:
      table-prefix: tb_
      id-type: assign_id
      logic-delete-field: deleted
      logic-delete-value: id
      logic-not-delete-value: 0
```

- 所有业务实体继承 `BaseAuditEntity`（仅保留自动填充必需的 `@TableField(fill = ...)`），不重复声明 `id`、四个审计字段与 `deleted`，不手写 `@TableId(type = ...)` 与 `@TableLogic`。
- 实体类名遵循下划线映射规则（如 `AuthAdmin` 自动对应 `tb_auth_admin`），无需标注 `@TableName`；仅当个别实体类名与表名不一致时，显式使用 `@TableName(value = "xxx", keepGlobalPrefix = true)` 保留全局 `tb_` 前缀。

### 统一虚拟删除、唯一索引与批量操作

- 业务数据删除一律为虚拟删除，表结构统一包含 `deleted BIGINT UNSIGNED NOT NULL DEFAULT 0`，逻辑删除时置为当前行主键 `id`。所有业务唯一约束必须将 `deleted` 纳入联合唯一索引（如 `uk_email_deleted (email, deleted)`），确保逻辑删除后重建或重复解绑/绑定不触发唯一键冲突。
- 审计列统一对齐 `AuditTimeAndAuditorMetaObjectHandler`：`create_time`（`NOT NULL DEFAULT CURRENT_TIMESTAMP`）、`create_user_id`（`BIGINT UNSIGNED NULL`）、`update_time`（`NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP`）、`update_user_id`（`BIGINT UNSIGNED NULL`）。
- **禁止在循环中逐条执行数据库写操作**：
  - 单条实体逻辑删除调用 `mapper.deleteById(entity)` 以触发 `updateFill` 记录删除人。
  - 按条件批量逻辑删除且需自动填充 `update_time` 与 `update_user_id` 时，使用单条 `mapper.update(new Entity(), wrapper.setSql(MybatisPlusConstants.LOGIC_DELETE_SET_SQL))`（因为全局 `logic-delete-value: id` 仅对 `delete*` 方法生效，对 `update` 方法不会自动改写 `deleted` 列）。
  - 批量插入统一使用 MyBatis Plus 3.5.14 原生 `BaseMapper.insert(Collection<T>)`，并在 MySQL JDBC 连接串开启 `rewriteBatchedStatements=true`。
- 复杂联表查询置于 `resources/mapper/*.xml` 中，显式列出全部字段并使用 `<resultMap>` 与 `#{}` 参数绑定，未删除值与状态值通过参数传入常量，不硬编码 `0` / `1`。搜索类查询使用右模糊（`likeRight`），避免左模糊或全模糊导致索引失效。

## 安全鉴权、网关与防越权规范

### 多账号双层鉴权与防绕过

- 全站采用 Sa-Token + JWT Simple 模式，管理员（`admin`）与普通用户（`user`）通过 `StpKit` 隔离会话，统一使用 `Authorization: Bearer <JWT>` 请求头，严禁将角色或权限集合写入 JWT Payload。
- 网关层（`epsda-gateway`）执行统一前置防线：最高优先级 `CorsWebFilter` 处理跨域与 `OPTIONS` 预检（同时保障 `401` / `403` 响应携带跨域头）；`SaReactorFilter` 白名单放行公开接口、按 `/api/admin/**` 与 `/api/app/**` 分端校验登录态，并对未归属任何已知账号体系且不在白名单的 `/api/**` 请求实施默认拒绝（返回 `403`）；放行后由 `GatewayHmacFilter` 追加动态签名头。
- 下游业务微服务引入 `epsda-common-security` 后自动启用 `GatewayHmacVerifyFilter`（校验签名、时间窗口与 Redis Nonce 防重放）与 `SaInterceptor`（执行 `@SaAdminCheck*` / `@SaUserCheck*` 组合注解鉴权），业务代码无需手写 JWT 解析过滤器。

### 防垂直越权与防水平越权铁律

- **垂直越权防护**：管理端涉及账号、角色、权限变更的写操作，除接口权限码校验外，必须遵守「权限不可超越自身」子集原则（通过领域守卫实时查库拦截非超管操作高权账号、越级分配角色/权限、修改自身角色以及创建通配符 `*` 权限）。
- **水平越权防护**：
  - 面向当前登录人的个人接口一律不接收前端传入 `userId`，直接从 `StpKit` 上下文读取登录 ID。
  - 按业务主键读写个人资源时，读操作必须校验归属人（不存在与归属不匹配统一返回 `ResultCode.RESOURCE_NOT_FOUND` 即 `404`，防止 ID 枚举）；改、删操作必须在 `WHERE` 条件中同时绑定主键与归属人 ID，避免先查后改的并发竞态。
  - 批量操作与外键引用（如地址、文件、订单关联）必须校验集合内全部目标与被引用资源均归属当前用户；私有 OSS 文件通过后端鉴权后签发短期预签名地址。

## 公共中间件与配置安全规范

- **缓存分层选型与一致性约束**：强一致跨实例共享数据（会话、权限集合、验证码、限流计数、防重放 Nonce）使用 `RedisService`；分布式互斥使用 `RedissonLockService`；读多写少且容忍短暂最终一致的热点元数据（字典、配置）才引入 `TwoLevelCacheService`。业务缓存 Key 与 Sa-Token 会话 Key 按前缀隔离，避免序列化冲突。使用两级缓存时应遵守三条实践约束：
  - 数据库写操作后的缓存失效必须通过 `TransactionSynchronizationManager` 在事务提交后（`afterCommit`）触发 `evict`，避免事务未提交时并发读回旧数据重新写回缓存。
  - 批量查询热点缓存数据严禁在循环中逐条回源造成 N+1，应采用「L1 Caffeine 批量筛查 → Redis `MGET` → MySQL 批量 `IN` 回源」的三级漏斗收敛，并缓存不可变集合防止污染本地缓存。
  - 全量刷新带防穿透空值占位的缓存时，除清理数据库现存键外，应通过 `RedisService.scanKeys` 按业务前缀非阻塞游标扫描一并清理 Redis 中的残留空值占位键，严禁使用阻塞主线程的 `KEYS *`。
- **消息队列与异步邮件**：跨服务发送消息优先使用 `RabbitMessageSender` 自动补齐 `messageId`、持久化与 Confirm/Returns 日志告警；纯文本异步邮件统一通过 `MailService.sendText` 投递；消费端沿用默认 `default-requeue-rejected: false` 防止毒丸消息死循环。
- **操作日志采集**：控制器写接口及高敏读接口通过 `@OperLog` 注解采集操作审计日志，`title` 留空时自动复用同方法 Swagger `@Operation(summary)`；切面在主请求线程完成 `StpKit` 操作人快照采样、敏感字段脱敏与报文截断，并经公共异步线程池与 `RabbitMessageSender` 投递至 RabbitMQ，由 `epsda-system-service` 幂等消费落库。
- **接口防重复提交与幂等**：管理端与公开写接口通过 `@Idempotent` 启用短时间窗防重（支持默认参数摘要与 SpEL 业务键）；`IdempotentAspect` 位于 `OperLogAspect` 内层，拦截重复请求时抛出 `IdempotentException`（HTTP `429`）并由外层操作日志切面记录失败审计。
- **人机行为验证码**：登录与发送邮箱验证码等场景集成 `tianai-captcha` 滑块验证，由 `epsda.auth.captcha.*` 与环境变量 `AUTH_CAPTCHA_ENABLED` 控制触发模式与总开关。
- **敏感配置隔离**：数据库、Redis、RabbitMQ、Nacos、阿里云 OSS、QQ 邮箱、`JWT_SECRET`、`GATEWAY_HMAC_SECRET` 及初始超管密码一律通过 `.env` 或配置中心注入，严禁硬编码进入代码库；任何新增环境变量必须同步更新根目录 `.env.template`。

## Git 分支与提交规范

- **分支约定**：新功能从 `develop` 切出 `feature/<模块名>` 分支，缺陷修复使用 `bug/<简述>`，开发完成后通过 Pull Request 合并回 `develop`。
- **原子提交约定**：按底层依赖顺序拆分提交（公共扩展 → 公共新模块 → 网关改造 → 业务模块），保证每一笔提交均可独立编译、评审上下文聚焦；提交信息遵循仓库既有风格 `feat: 中文简述`、`fix: 中文简述`、`docs: 中文简述`、`refactor: 中文简述`。
