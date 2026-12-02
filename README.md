# epsda-java-base-backend

基于 Spring Boot 3.5、Spring Cloud 2025 与 Spring Cloud Alibaba 2025（Nacos 3.x）构建的企业级微服务后端基础脚手架，配套后台管理前端仓库 `epsda-java-base-frontend`。本项目面向新业务系统的快速起步，提供开箱即用的网关鉴权、多账号 RBAC 权限管理、数据字典、全站操作日志与单点解耦的公共基础设施能力。

## 核心特性

- **多账号双层鉴权与防越权**：基于 Sa-Token 1.42.0 与 JWT Simple 模式，隔离管理员（`admin`）与普通用户（`user`）两套会话体系。网关层由 `CorsWebFilter`、`SaReactorFilter` 与 `GatewayHmacFilter` 组成前置防线，下游微服务通过 `GatewayHmacVerifyFilter`（校验签名、时间窗口与 Redis Nonce 防重放）和 `SaInterceptor` 执行方法级注解鉴权，同时集成天爱行为滑块验证码以及垂直、水平越权防护机制。
- **完整认证与权限底座**：提供邮箱验证码异步发信、普通用户注册、多端登录与会话管理、管理员与普通用户管理、角色与动态权限菜单树管理，支持空库首次启动自动幂等初始化超级管理员账号，以及账号禁用或删除时的实时踢下线与权限缓存失效。
- **系统元数据与审计治理**：提供数据字典管理及 Caffeine + Redis 两级缓存加速（含防穿透空值占位、事务提交后精准失效与 OpenFeign 内部只读接口），并通过 RabbitMQ 异步消费落库全站操作日志，支持管理端多维查询与保留天数清理。
- **单点解耦公共基础设施**：将 `epsda-common` 拆分为 13 个职责单一的公共模块，统一通过 Spring Boot 3 的 `AutoConfiguration.imports` 按需自动装配，并标注 `@ConditionalOnMissingBean` 支持业务服务按需覆写。
- **统一工程与数据规范**：各业务服务使用独立的 Flyway 迁移历史表，MyBatis Plus 统一采用全局配置优先与 `deleted = id` 虚拟删除策略，配合 MapStruct 与 Lombok 消除样板代码，内置 Knife4j 5（OpenAPI 3）接口文档。

## 技术栈

| 组件 | 版本 | 说明 |
| :--- | :--- | :--- |
| Java | `17` | 基础开发语言版本 |
| Spring Boot | `3.5.13` | 基础应用框架 |
| Spring Cloud | `2025.0.0` | 微服务网关、OpenFeign 与 LoadBalancer |
| Spring Cloud Alibaba / Nacos | `2025.0.0.0` | 服务发现与配置中心（对应 Nacos 3.x） |
| MyBatis Plus | `3.5.14` | ORM 持久层（配合 MySQL 8 与 Flyway） |
| Sa-Token | `1.42.0` | 多账号认证与 RBAC 鉴权（JWT Simple + RedisTemplate） |
| Redisson / Caffeine | `3.52.0` / BOM 托管 | 分布式锁与本地、分布式两级缓存 |
| RabbitMQ / Spring Mail | BOM 托管 | 异步消息投递与邮件发信 |
| MapStruct / Lombok | `1.6.3` / `1.18.46` | 对象映射与代码简化（含 `lombok-mapstruct-binding` `0.2.0`） |
| Knife4j | `5.2.2` | OpenAPI 3 / Jakarta 接口文档 |
| 阿里云 OSS SDK | `3.18.5` | 对象存储文件上传与访问签名 |
| 天爱行为验证码 | `1.5.6` | 登录与高敏操作滑块行为校验 |
| `springboot3-dotenv` | `5.1.0` | 本地 `.env` 环境变量加载 |

## 工程结构与模块说明

```text
epsda-java-base-backend/
├── AGENTS.md                        # 后端工程与 AI 协作开发规范
├── LICENSE                          # MIT 开源协议
├── README.md                        # 仓库说明文档
├── docs/
│   └── new-business-guide.md        # 新业务开发接入指南
└── epsda-java-base/                 # Maven 聚合根工程
    ├── pom.xml                      # 父 POM（统一版本属性与 dependencyManagement）
    ├── .env.template                # 环境变量配置模板
    ├── epsda-gateway/               # 统一入口网关服务
    ├── epsda-auth/                  # 用户认证与 RBAC 服务（api + service）
    ├── epsda-system/                # 系统基础元数据服务（api + service）
    └── epsda-common/                # 公共基础设施模块集合（13 个子模块）
```

### 核心服务一览

| 模块 | 默认端口 | 职责定位 | Flyway 历史表 | 详细文档 |
| :--- | :--- | :--- | :--- | :--- |
| `epsda-gateway` | `8081` | 统一入口网关、跨域处理、分端登录态校验与 HMAC 动态签名转发 | 无 | [README](./epsda-java-base/epsda-gateway/README.md) |
| `epsda-auth-service` | `8082` | 多账号认证、行为验证码、RBAC 账号、角色与权限菜单管理 | `flyway_schema_history_auth` | [README](./epsda-java-base/epsda-auth/README.md) |
| `epsda-system-service` | `8083` | 数据字典维护与两级缓存消费、全站操作日志异步落库与治理 | `flyway_schema_history_system` | [README](./epsda-java-base/epsda-system/README.md) |

### 公共模块一览（`epsda-common`）

| 模块 | 职责说明 | 详细文档 |
| :--- | :--- | :--- |
| `epsda-common-core` | 通用工具类（如 `JsonUtil`、`HmacSignUtil`、`TimestampUtil`）、MapStruct 全局基础配置与公共异步线程池 | [README](./epsda-java-base/epsda-common/epsda-common-core/README.md) |
| `epsda-common-domain` | 统一响应 `ResultWrapper`、分页 `PageResult`、错误码 `ResultCode` 与公共常量枚举 | [README](./epsda-java-base/epsda-common/epsda-common-domain/README.md) |
| `epsda-common-biz-exception` | 业务异常基类、模块专属异常与 Servlet 全局异常处理器 | [README](./epsda-java-base/epsda-common/epsda-common-biz-exception/README.md) |
| `epsda-common-mybatis-plus` | 审计实体基类 `BaseAuditEntity`、自动填充处理器与逻辑删除常量 | [README](./epsda-java-base/epsda-common/epsda-common-mybatis-plus/README.md) |
| `epsda-common-redis` | RedisTemplate 封装与非阻塞游标扫描能力 | [README](./epsda-java-base/epsda-common/epsda-common-redis/README.md) |
| `epsda-common-cache` | Caffeine + Redis 两级缓存与防穿透空值占位封装 | [README](./epsda-java-base/epsda-common/epsda-common-cache/README.md) |
| `epsda-common-security` | 多账号 `StpKit`、组合鉴权注解、网关 HMAC 验签与防重放过滤器 | [README](./epsda-java-base/epsda-common/epsda-common-security/README.md) |
| `epsda-common-swagger` | Knife4j / OpenAPI 3 自动配置与全局鉴权头声明 | [README](./epsda-java-base/epsda-common/epsda-common-swagger/README.md) |
| `epsda-common-rabbitmq` | RabbitMQ 消息发送封装、持久化与 Confirm/Returns 告警 | [README](./epsda-java-base/epsda-common/epsda-common-rabbitmq/README.md) |
| `epsda-common-mail` | 基于 RabbitMQ 与 Spring Mail 的异步邮件投递 | [README](./epsda-java-base/epsda-common/epsda-common-mail/README.md) |
| `epsda-common-aliyunoss` | 阿里云 OSS 文件上传、校验与签名访问封装 | [README](./epsda-java-base/epsda-common/epsda-common-aliyunoss/README.md) |
| `epsda-common-operlog` | 全站操作日志 AOP 采集与异步上报 | [README](./epsda-java-base/epsda-common/epsda-common-operlog/README.md) |
| `epsda-common-idempotent` | 基于 Redis 与 Redisson 的防重复提交与幂等控制 | [README](./epsda-java-base/epsda-common/epsda-common-idempotent/README.md) |

## 快速开始

### 环境准备

本地运行需要准备 JDK 17、Maven 3.9+、MySQL 8、Redis、Nacos 3.x 与 RabbitMQ。如需启用邮箱验证码或头像上传功能，还需准备 QQ 邮箱 SMTP 授权码与阿里云 OSS Bucket。

### 环境变量配置

进入 `epsda-java-base/` 目录，复制 `.env.template` 为 `.env` 并按本地环境填写配置：

- **数据库与库名**：配置 `DATABASE_HOST`、`DATABASE_PORT`、`DATABASE_USERNAME`、`DATABASE_PASSWORD`，以及 `AUTH_DATABASE_NAME`、`SYSTEM_DATABASE_NAME`（开发期可指向同一个数据库，生产期可按服务拆库）。
- **中间件配置**：配置 `REDIS_*`、`RABBITMQ_*` 以及 `NACOS_HOST`、`NACOS_USERNAME`、`NACOS_PASSWORD`、`NACOS_NAMESPACE`。
- **安全与网关签名**：填写一致的 `JWT_SECRET`、`GATEWAY_HMAC_ENABLED` 与 `GATEWAY_HMAC_SECRET`。
- **邮件与对象存储**：按需填写 `SPRING_MAIL_*` 与 `ALIYUN_OSS_*`。
- **初始超管与行为验证**：填写 `INIT_ADMIN_EMAIL`、`INIT_ADMIN_USERNAME`、`INIT_ADMIN_PASSWORD`、`INIT_ADMIN_NICKNAME` 与 `AUTH_CAPTCHA_ENABLED`。

使用 IDEA 启动各微服务时，需要将 Run Configuration 中的 **Working directory** 设为 `.env` 所在的 `epsda-java-base` 目录。同时注意核对 `.env` 中的 `NACOS_PASSWORD` 变量名，确保与各服务 `bootstrap.yml` 中的环境变量占位符保持一致。

### 启动与验证

先在 MySQL 中创建对应的数据库并启动 Nacos、Redis 与 RabbitMQ，随后依次启动 `epsda-gateway`（`8081`）、`epsda-auth-service`（`8082`）与 `epsda-system-service`（`8083`）。服务启动时由 Flyway 自动执行建表与种子数据迁移，空库首次启动 `epsda-auth-service` 会自动按 `INIT_ADMIN_*` 创建初始超级管理员。各服务接口文档可直接访问 `http://localhost:8082/doc.html` 与 `http://localhost:8083/doc.html`。

常用 Maven 构建与测试命令如下：

```bash
mvn -f epsda-java-base/pom.xml clean package
mvn -f epsda-java-base/pom.xml test
```

## 作为 GitHub 模板创建新项目

在 GitHub 仓库页面点击 **Use this template** -> **Create a new repository**（或在新建仓库页的 **Start with a template** 下拉框中选择本仓库），保持 **Include all branches** 为关闭，基于默认分支 `main` 生成干净的新仓库后再切出业务项目的 `develop` 分支。

新项目初始化时建议遵循以下约定：

- 重新创建独立的 `.env` 文件并更换全新的 `JWT_SECRET`、`GATEWAY_HMAC_SECRET` 与初始超管密码。
- 新增业务微服务时遵循聚合父 POM + `epsda-<biz>-api` / `epsda-<biz>-service`（或替换为业务前缀）双子模块结构。
- 在 `epsda-gateway` 中补充新服务的 `/api/**` 路由规则，并按需引入 `epsda-common-*` 公共模块复用基础设施能力。

## 开发规范与开源协议

新增业务微服务的完整落地步骤请参考 [新业务开发接入指南](./docs/new-business-guide.md)；详细工程分层、编码约定、安全防越权、MyBatis Plus 与 Git 提交规范请查阅仓库根目录的 [AGENTS.md](./AGENTS.md)。本项目基于 [MIT License](./LICENSE) 开源。
