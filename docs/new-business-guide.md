# 新业务开发接入指南

本指南面向基于当前脚手架新增一个完整业务微服务（下文以 `<biz>` 占位，如 `order`、`product`）的端到端落地流程。开始开发前建议配合根目录的 [AGENTS.md](../AGENTS.md) 与 [README.md](../README.md) 一并查阅。

## 创建聚合与双子模块结构

在 `epsda-java-base/` 下新建聚合模块 `epsda-<biz>/`（`<packaging>pom</packaging>`），并在其内部拆分 `epsda-<biz>-api` 与 `epsda-<biz>-service` 两个子模块。

### 注册聚合根与依赖管理

1. 在根工程 `epsda-java-base/pom.xml` 的 `<modules>` 中注册 `epsda-<biz>`（避免把孙子模块平铺到根 POM）。
2. 在根工程 `epsda-java-base/pom.xml` 的 `<dependencyManagement>` 中声明 `org.epsda:epsda-<biz>-api`（版本统一使用 `${project.version}`）；所有子模块引入内部模块与已托管依赖时一律**不写 `<version>`**。

### 子模块依赖划分原则

- **`epsda-<biz>-api`**：对外共享契约层，仅引入 `epsda-common-domain`、`jakarta.validation-api` 与 `provided` 范围的 `lombok`，不引入 Web Server 与数据库连接依赖；文档注解模块 `epsda-common-swagger` 按 `<optional>true</optional>` 声明。若需暴露跨服务内部调用接口，参考 `epsda-system-api` 引入 `spring-cloud-starter-openfeign` 与 `spring-web`（`@FeignClient` 接口类上不标注 `@RequestMapping`）。
- **`epsda-<biz>-service`**：业务实现层，引入自身 `epsda-<biz>-api` 后，按需装配以下基础依赖：
  - **核心标配**：`epsda-common-core`、`epsda-common-domain`、`epsda-common-biz-exception`、`epsda-common-swagger`、`epsda-common-mybatis-plus`、`epsda-common-security`、`epsda-common-operlog`、`epsda-common-idempotent`，以及 `spring-boot-starter-web`、`spring-boot-starter-aop`、`spring-boot-starter-validation`、Nacos（`discovery` / `config`）、`spring-cloud-starter-loadbalancer`、Sa-Token（`sa-token-spring-boot3-starter`、`sa-token-jwt`、`sa-token-redis-template`、`commons-pool2`）、`mysql-connector-j` 与 Flyway（`flyway-core`、`flyway-mysql`）。
  - **按需扩展**：需要 Redis 或分布式锁时引入 `epsda-common-redis`，需要两级缓存时引入 `epsda-common-cache`，需要消息队列时引入 `epsda-common-rabbitmq`。

## 定义契约、错误码与专属异常

### 编写 `api` 契约

在 `epsda-<biz>-api` 中按职责拆分常量类（路径前缀与权限标识）、枚举、请求 DTO 与响应 VO：

- 64 位雪花主键 ID 及关联外键 ID 在 VO 中统一标注 `@JsonFormat(shape = JsonFormat.Shape.STRING)`（新增接口直接返回 `ResultWrapper<String>`），避免前端 JavaScript 精度丢失。
- DTO 与 VO 字段统一标注 `@Schema`（含 `requiredMode` 与示例值）。

### 登记错误码分段与专属异常

1. 在 `epsda-common-domain` 的 `ResultCode` 中按百位分段新增模块业务错误码，避开已有分段（`auth`：`001-099`，`dict`：`101-199`，`oper_log`：`201-299`，`param`：`301-399`），新业务模块可从 `401-499` 起编，7 位编码格式为 `A/B + 3 位 HTTP 状态码 + 3 位细分业务码`。
2. 在 `epsda-common-biz-exception` 下新建继承自 `BusinessException` 的专属异常类（例如 `<Biz>Exception`），业务代码严禁直接 `throw new BusinessException(...)`。

## 设计数据表与 Flyway 迁移脚本

在 `epsda-<biz>-service/src/main/resources/db/migration/` 下新建初始脚本 `V1.0.0__init_<biz>_schema.sql`，顶部必须携带标准文件头元数据块，建表需遵循以下约束：

- 表名统一以 `tb_` 开头，使用 InnoDB 与 `utf8mb4` 字符集，不使用数据库物理外键、级联或存储过程。
- 统一包含 `deleted BIGINT UNSIGNED NOT NULL DEFAULT 0`，所有业务唯一约束必须将 `deleted` 纳入联合唯一索引（如 `uk_code_deleted (code, deleted)`）。
- 审计列统一对齐 `AuditTimeAndAuditorMetaObjectHandler`：`create_time`（`NOT NULL DEFAULT CURRENT_TIMESTAMP`）、`create_user_id`（`BIGINT UNSIGNED NULL`）、`update_time`（`NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP`）、`update_user_id`（`BIGINT UNSIGNED NULL`）。
- 在 `bootstrap.yml` 中配置独立的 `spring.flyway.table: flyway_schema_history_<biz>`，兼顾开发期共享库与生产期独立库。

## 配置服务与编写核心代码

### 启动类与 `bootstrap.yml`

启动类不添加冗余的 `@EnableDiscoveryClient`；仅当需要调用其他微服务的 Feign 客户端时显式添加 `@EnableFeignClients(clients = { ... })`，严禁扫描自身 Feign 包以免与内部控制器产生 Bean 冲突。

`bootstrap.yml` 需包含独立端口环境变量、独立库名环境变量（开发期可指向公共库）、独立 Flyway 历史表，以及与网关一致的全局配置：

```yaml
server:
  port: ${BIZ_SERVICE_PORT:8084}

spring:
  application:
    name: epsda-<biz>-service
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://${DATABASE_HOST:127.0.0.1}:${DATABASE_PORT:3306}/${BIZ_DATABASE_NAME:}?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true&rewriteBatchedStatements=true
    username: ${DATABASE_USERNAME:root}
    password: ${DATABASE_PASSWORD:}
  flyway:
    enabled: true
    locations: classpath:db/migration
    table: flyway_schema_history_<biz>
    baseline-on-migrate: true
    encoding: UTF-8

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

sa-token:
  token-name: Authorization
  token-prefix: Bearer
  timeout: 2592000
  active-timeout: -1
  is-concurrent: true
  is-share: false
  is-log: false
  jwt-secret-key: ${JWT_SECRET}

gateway:
  hmac:
    enabled: ${GATEWAY_HMAC_ENABLED:true}
    secret: ${GATEWAY_HMAC_SECRET:}
    expire-millis: 300000

springdoc:
  packages-to-scan: org.epsda.<biz>.service.controller
  paths-to-match: /api/**

epsda:
  swagger:
    enabled: true
    title: <业务名称> API
    version: 1.0.0
    security:
      enabled: true
      scheme-name: Authorization
      header-name: Authorization
      description: 认证令牌（格式：Bearer <JWT>）
  operlog:
    enabled: true
    queue: epsda.operlog.record
```

### 实体、映射与控制器范式

- 业务实体统一继承 `BaseAuditEntity` 并标注 `@EqualsAndHashCode(callSuper = true)`，不重复声明 `id`、四个审计字段与 `deleted`，不在实体上硬编码 `@TableId` 与 `@TableLogic`。
- MapStruct 转换器统一标注 `@Mapper(config = MapStructConfig.class)`；Service 层统一采用接口 + `impl` 实现分离。
- Controller 接口必须声明完整路径（不允许裸 `@GetMapping` / `@PostMapping`），按需组合 `@SaAdminCheckPermission` / `@SaUserCheckLogin`、`@Idempotent` 与 `@OperLog`，免登录公开接口需额外标注 `@SecurityRequirements`：

```java
@Tag(name = "示例业务管理", description = "管理端示例业务分页、详情、新增与修改")
@RestController
@RequestMapping("/api/admin/<biz>")
@RequiredArgsConstructor
public class AdminExampleController {

    private static final String OPER_LOG_MODULE = "示例业务管理";

    private final ExampleService exampleService;

    @Operation(summary = "分页查询列表")
    @SaAdminCheckPermission("<biz>:example:list")
    @GetMapping("/page")
    public ResultWrapper<PageResult<ExampleVO>> page(@Valid ExamplePageQuery query) {
        return ResultWrapper.success(exampleService.pageExamples(query));
    }

    @Operation(summary = "新增示例记录")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.CREATE)
    @SaAdminCheckPermission("<biz>:example:create")
    @PostMapping("/create")
    public ResultWrapper<String> create(@Valid @RequestBody ExampleCreateRequest request) {
        return ResultWrapper.success(String.valueOf(exampleService.createExample(request)));
    }
}
```

### 读取系统参数（按需）

需要由管理员在后台调整的业务参数（开关、文案、数值阈值等），优先放进系统参数服务，而不是写死在常量或配置文件里；技术调优项与安全策略仍使用 `@ConfigurationProperties` 配合 Nacos。接入方式参考 `epsda-auth-service` 的 `SystemParamService`：

- 引入 `epsda-system-api`，启动类声明 `@EnableFeignClients(clients = ParamInternalFeignClient.class)`，并在 `spring.cloud.openfeign.client.config.paramInternalFeignClient` 下配置较短的连接与读取超时。
- 参数键登记到 `SystemParamKeys`，默认值通过 `epsda-system-service` 的增量 Flyway 脚本预置为内置参数（`builtin = 1`）。
- 在本服务内封装读取方法，参数不存在、为空或 `FeignException` 时回退到本服务常量或配置值并输出 `warn` 日志，避免系统服务不可用时阻断业务；一次需要多个参数时使用 `batchGetValues` 合并为一次调用。
- 参数值在系统服务侧带两级缓存，修改后其他实例最长约 2 分钟生效；需要前端在登录前读取的参数，加入 `SystemParamKeys.PUBLIC_KEYS` 白名单，经 `/api/public/system/params` 返回。

## 接入网关路由与权限菜单

1. **配置网关路由**：在 `epsda-gateway/src/main/resources/bootstrap.yml` 的 `spring.cloud.gateway.server.webflux.routes` 下新增服务路由（例如匹配 `/api/admin/<biz>/**` 或 `/api/app/<biz>/**`），**不使用 `StripPrefix`**，严禁配置 `/internal/**` 路由。免登录的只读配置接口统一放在 `/api/public/<biz>/**` 下，只需把该路径加入路由，网关白名单已默认放行 `/api/public/**`；其他免登录接口仍需将路径补充至 `gateway.auth.white-list`。
2. **录入权限菜单**：通过管理端「权限菜单管理」页面（或向 `epsda-auth-service` 追加增量 Flyway 脚本）配置目录、叶子菜单与按钮权限节点，确保按钮 `authMark` 与后端 `@SaAdminCheckPermission` 及前端权限常量完全一致；菜单图标填写 Remix Icon 完整名称（如 `ri:equalizer-line`），与现有菜单保持一致。

## 接入自检清单

- **环境变量同步**：若新增了端口或中间件环境变量，同步更新 `epsda-java-base/.env.template` 与本地 `.env`。
- **零魔法值与防越权**：状态码、缓存前缀、权限标识收敛至常量或枚举；个人端接口直接从 `StpKit` 读取登录 ID 并校验资源归属。
- **虚拟删除规范**：单条删除调用 `mapper.deleteById(entity)` 以触发 `updateFill`；按条件批量删除使用 `mapper.update(new Entity(), wrapper.setSql(MybatisPlusConstants.LOGIC_DELETE_SET_SQL))`。
- **模块文档**：在 `epsda-<biz>/README.md` 中补齐模块定位、配置属性表与接口清单。
