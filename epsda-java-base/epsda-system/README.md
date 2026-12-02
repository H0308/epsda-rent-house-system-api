# epsda-system

系统基础元数据微服务，承载管理端数据字典与系统参数管理、两级缓存加速消费、供其他后端微服务调用的 OpenFeign 内部只读客户端，以及全站操作日志的 RabbitMQ 异步消费落库与管理端查询清理能力。模块按契约与实现拆分为两个子模块：

- `epsda-system-api`：对外共享常量、枚举、请求 DTO、响应 VO 与 OpenFeign 内部只读客户端 `DictInternalFeignClient`、`ParamInternalFeignClient`。
- `epsda-system-service`：核心业务实现层，承载实体、Mapper、MapStruct 转换器、两级缓存封装、RabbitMQ 操作日志消费者、管理端维护接口、内部只读接口与 Flyway 迁移脚本。

## 核心能力与设计约束

- **两级缓存与防穿透**：基于 `epsda-common-cache` 的 `TwoLevelCacheService` 按 `system:dict:items:{dictCode}` 缓存启用状态的字典选项列表（Caffeine L1 + Redis L2），L2 过期时间附加随机抖动防雪崩；对不存在或已禁用的 `dictCode` 写入短 TTL 空值占位防缓存穿透。
- **事务提交后精准失效**：字典类型与字典项的新增、编辑、启停及虚拟删除均通过 `TransactionSynchronizationManager` 在数据库事务提交后再执行 `evict`，避免脏读回填；支持管理端按编码或全量手动刷新缓存。
- **编码只读与内置保护**：字典类型编码 `dictCode` 创建后只读不可修改，防止下游业务和缓存键漂移；`builtin = 1` 的系统内置字典不允许禁用或删除；存在未删除字典项的字典类型拒绝删除。
- **系统参数键值配置**：`tb_sys_param` 以「一个参数键对应一个参数值」存放可由管理员在后台调整的业务参数。参数键 `paramKey` 与值类型 `valueType` 创建后只读不可修改；保存时按值类型校验参数值（`NUMBER` 须可解析为数字，`BOOLEAN` 仅允许 `true` / `false`，`JSON` 须为对象或数组）；`builtin = 1` 的内置参数仅可通过 Flyway 脚本预置，允许修改参数值但不允许删除。参数值按 `system:param:value:{paramKey}` 写入两级缓存，不存在的参数键写入空值占位防穿透，编辑与删除后在事务提交后失效缓存。由于本地一级缓存不做跨实例广播，修改后其他实例最长需等待 `l1-ttl-seconds` 才读到新值。
- **全站操作日志异步消费与治理**：监听 `epsda.operlog.record` 持久队列接收全站微服务（管理端、普通用户端及认证接口）上报的 `OperLogEvent`，通过 `(event_id, deleted)` 联合唯一索引保障消费幂等；列表分页显式排除大文本报文列避免回表拖慢查询；严格继承 `BaseAuditEntity` 并支持单条虚拟删除、批量虚拟删除与按保留天数虚拟清理。
- **内外接口物理隔离**：管理端接口位于 `/api/admin/system/**`，受网关登录态校验、HMAC 动态签名及 Sa-Token 权限注解保护；免登录公开接口位于 `/api/public/system/**`，经网关白名单放行但仍校验 HMAC 签名，只返回 `SystemParamKeys.PUBLIC_KEYS` 白名单内的参数；跨服务内部只读接口位于 `/internal/system/dict/**` 与 `/internal/system/param/**`，不配置网关路由且不暴露在 Knife4j `/api/**` 文档中。

## 数据库与 Flyway 迁移

服务采用独立 Flyway 历史表 `flyway_schema_history_system`，兼容与 `epsda-auth-service` 共用数据库或独立建库两种部署模式：

- `src/main/resources/db/migration/V1.0.0__init_system_dict_schema.sql`：创建 `tb_dict_type` 与 `tb_dict_data` 两张表，统一采用 `deleted = id` 虚拟删除与联合唯一索引。
- `src/main/resources/db/migration/V1.0.1__init_system_dict_seed_data.sql`：初始化内置示例字典 `common_enable_status`（通用启停状态）。
- `src/main/resources/db/migration/V1.0.2__init_system_oper_log_schema.sql`：创建 `tb_oper_log` 操作日志表（含审计字段、虚拟删除标识、幂等唯一索引与高频查询索引）。
- `src/main/resources/db/migration/V1.0.3__init_system_oper_log_dict_seed_data.sql`：初始化操作日志内置字典 `system_oper_type`（操作类型）与 `system_oper_status`（操作结果状态）。
- `src/main/resources/db/migration/V1.0.4__init_system_param_schema.sql`：创建 `tb_sys_param` 系统参数表（参数键与 `deleted` 联合唯一索引）。
- `src/main/resources/db/migration/V1.0.5__init_system_param_seed_data.sql`：预置内置参数 `sys.site_name`（系统名称，默认 `EPSDA后台管理`）与 `sys.default_avatar_url`（默认头像地址），参数键常量见 `SystemParamKeys`。
- `src/main/resources/db/migration/V1.0.6__init_user_register_param.sql`：预置内置参数 `sys.user_register_enabled`（普通用户注册开关，BOOLEAN，默认 `true`）。
- `src/main/resources/db/migration/V1.0.7__init_mail_template_params.sql`：预置内置参数 `mail.verify_code_template`、`mail.password_reset_by_admin_template`、`mail.password_reset_by_self_template`（验证码邮件与两种重置密码邮件的正文模板），默认值与原有邮件文案一致，参数备注中列出可用占位符。

系统参数的菜单与按钮权限由 `epsda-auth-service` 的 `V1.0.6__init_param_permissions.sql` 初始化。

## 环境与配置说明

### `.env` 环境变量

启动 `epsda-system-service` 前需在工程根目录 `.env` 中确认配置了 `DATABASE_HOST`、`DATABASE_PORT`、`SYSTEM_DATABASE_NAME`、`DATABASE_USERNAME`、`DATABASE_PASSWORD`、`REDIS_*`、`RABBITMQ_*`、`NACOS_*`、`JWT_SECRET` 与 `GATEWAY_HMAC_SECRET`（与 `epsda-gateway`、`epsda-auth-service` 共用 Redis、RabbitMQ、JWT 密钥和 HMAC 密钥）。

### 业务配置项（`epsda.system.dict`）

对应配置属性类 `org.epsda.system.service.config.SystemDictProperties`：

| 配置项 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `epsda.system.dict.l1-ttl-seconds` | `120` | 字典本地一级缓存（Caffeine）有效期（秒） |
| `epsda.system.dict.l2-ttl-seconds` | `21600` | 字典二级分布式缓存（Redis）基础有效期（秒） |
| `epsda.system.dict.l2-ttl-jitter-seconds` | `300` | 二级缓存有效期随机抖动上限（秒） |
| `epsda.system.dict.max-batch-codes` | `50` | 单次批量查询允许的最大字典编码数 |

### 业务配置项（`epsda.system.param`）

对应配置属性类 `org.epsda.system.service.config.SystemParamProperties`：

| 配置项 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `epsda.system.param.l1-ttl-seconds` | `120` | 参数本地一级缓存（Caffeine）有效期（秒） |
| `epsda.system.param.l2-ttl-seconds` | `21600` | 参数二级分布式缓存（Redis）基础有效期（秒） |
| `epsda.system.param.l2-ttl-jitter-seconds` | `300` | 二级缓存有效期随机抖动上限（秒） |
| `epsda.system.param.max-batch-keys` | `50` | 单次批量查询允许的最大参数键数 |

## 接口清单

管理端接口以 `/api/admin/system` 开头，免登录公开接口以 `/api/public/system` 开头，统一返回 `ResultWrapper<T>`，64 位雪花主键均以字符串序列化。

### 字典类型管理（`/api/admin/system/dict/types`）

| 方法 | 路径 | 所需权限标识 | 说明 |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/admin/system/dict/types/page` | `system:dict:type:list` | 分页查询字典类型列表（支持编码/名称右模糊与状态过滤） |
| `GET` | `/api/admin/system/dict/types/{id}` | `system:dict:type:list` | 查询字典类型详情 |
| `POST` | `/api/admin/system/dict/types/create` | `system:dict:type:create` | 新增字典类型 |
| `PUT` | `/api/admin/system/dict/types/{id}` | `system:dict:type:update` | 编辑字典类型（编码不可改，内置字典禁止禁用） |
| `PUT` | `/api/admin/system/dict/types/{id}/status` | `system:dict:type:status` | 启用或禁用字典类型 |
| `DELETE` | `/api/admin/system/dict/types/{id}` | `system:dict:type:delete` | 虚拟删除字典类型（内置或存在字典项时拒绝） |

### 字典项管理（`/api/admin/system/dict/items`）

| 方法 | 路径 | 所需权限标识 | 说明 |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/admin/system/dict/items/page` | `system:dict:item:list` | 分页查询指定字典类型下的字典项 |
| `GET` | `/api/admin/system/dict/items/list` | `system:dict:item:list` | 按 `dictTypeId` 查询全部字典项（含禁用项） |
| `POST` | `/api/admin/system/dict/items/create` | `system:dict:item:create` | 新增字典项（设为默认项时自动取消同类型其他默认标记） |
| `PUT` | `/api/admin/system/dict/items/{id}` | `system:dict:item:update` | 编辑字典项 |
| `PUT` | `/api/admin/system/dict/items/{id}/status` | `system:dict:item:status` | 启用或禁用字典项 |
| `DELETE` | `/api/admin/system/dict/items/{id}` | `system:dict:item:delete` | 虚拟删除字典项 |

### 公开系统参数（`/api/public/system`，无需登录）

| 方法 | 路径 | 鉴权要求 | 说明 |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/public/system/params` | 无 | 返回 `SystemParamKeys.PUBLIC_KEYS` 白名单内参数的键值映射（当前仅 `sys.site_name`），未配置的参数不出现在映射中 |

新增前端需要在登录前读取的参数时，先在 `SystemParamKeys.PUBLIC_KEYS` 中登记参数键，再由前端按键名读取。不要把敏感参数加入白名单。

### 管理端业务只读消费与缓存运维

| 方法 | 路径 | 鉴权要求 | 说明 |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/admin/system/dict/data/options/{dictCode}` | `@SaAdminCheckLogin` | 按编码查询启用状态的轻量选项列表 |
| `GET` | `/api/admin/system/dict/data/options/batch` | `@SaAdminCheckLogin` | 批量查询多个编码的启用选项映射（参数 `codes`） |
| `POST` | `/api/admin/system/dict/cache/refresh` | `system:dict:cache:refresh` | 全量清理字典两级缓存 |
| `POST` | `/api/admin/system/dict/cache/refresh/{dictCode}` | `system:dict:cache:refresh` | 刷新并预热单个字典缓存 |

### 操作日志管理（`/api/admin/system/oper-logs`）

| 方法 | 路径 | 所需权限标识 | 说明 |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/admin/system/oper-logs/page` | `system:operlog:list` | 分页查询操作日志轻量列表（排除大文本报文列，支持多维度筛选） |
| `GET` | `/api/admin/system/oper-logs/{id}` | `system:operlog:list` | 查询单条操作日志完整详情（含脱敏入参、响应摘要、异常原因与 UA） |
| `DELETE` | `/api/admin/system/oper-logs/{id}` | `system:operlog:delete` | 虚拟删除单条操作日志 |
| `POST` | `/api/admin/system/oper-logs/batch-delete` | `system:operlog:delete` | 批量虚拟删除指定 ID 列表的操作日志（单次最多 100 条） |
| `POST` | `/api/admin/system/oper-logs/clean` | `system:operlog:clean` | 按保留天数虚拟清理历史操作日志（返回实际清理条数） |

### 系统参数管理（`/api/admin/system/params`）

| 方法 | 路径 | 所需权限标识 | 说明 |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/admin/system/params/page` | `system:param:list` | 分页查询系统参数列表（支持参数键/名称右模糊与值类型过滤） |
| `GET` | `/api/admin/system/params/{id}` | `system:param:list` | 查询系统参数详情 |
| `POST` | `/api/admin/system/params/create` | `system:param:create` | 新增系统参数（按值类型校验参数值） |
| `PUT` | `/api/admin/system/params/{id}` | `system:param:update` | 编辑参数名称、参数值与备注（参数键与值类型不可改） |
| `DELETE` | `/api/admin/system/params/{id}` | `system:param:delete` | 虚拟删除系统参数（内置参数拒绝删除） |

## 其他微服务接入 OpenFeign 只读客户端

本模块采用 OpenFeign 抽取模式：`epsda-system-api` 中直接提供带 `@FeignClient` 注解的 `DictInternalFeignClient`、`ParamInternalFeignClient` 接口并引入 `spring-cloud-starter-openfeign`，服务提供方由 `InternalDictController`、`InternalParamController` 分别实现接口契约。

其他业务微服务（已引入 `spring-cloud-starter-loadbalancer`）只需引入 `epsda-system-api`：

```xml
<dependency>
    <groupId>org.epsda</groupId>
    <artifactId>epsda-system-api</artifactId>
</dependency>
```

在消费方启动类上扫描指定客户端或包路径即可直接注入 `DictInternalFeignClient` 调用：

```java
@EnableFeignClients(clients = {DictInternalFeignClient.class})
// 或 @EnableFeignClients(basePackages = "org.epsda.system.api.feign")
@SpringBootApplication
public class XxxServiceApplication {
}
```

可调用的内部只读方法：

- `listEnabledOptions(dictCode)`：查询单个字典的启用选项列表
- `batchListEnabledOptions(codes)`：批量查询多个字典的启用选项映射
- `getItemLabel(dictCode, itemValue)`：按编码和值翻译展示文案
- `isValidItemValue(dictCode, itemValue)`：校验入参值是否为启用状态的有效字典值

`ParamInternalFeignClient` 提供的内部只读方法（需在 `@EnableFeignClients(clients = ...)` 中一并声明）：

- `getValue(paramKey)`：按参数键查询参数值，参数不存在时返回 `null`，由调用方自行决定如何处理缺失
- `batchGetValues(keys)`：批量查询多个参数键的参数值映射（单次最多 `max-batch-keys` 个），不存在的参数键不出现在映射中

参数值统一以字符串返回，调用方按该参数的值类型自行转换（如 `Long.parseLong`、`Boolean.parseBoolean` 或 `JsonUtil.fromJson`）。在登录等高频路径读取参数时，建议调用方再加一层短 TTL 本地缓存，避免每次请求都发起远程调用。

## 接口文档与本地调试

服务默认监听 `8083` 端口（可通过 `SYSTEM_SERVICE_PORT` 覆盖）：

- Knife4j 在线文档：`http://127.0.0.1:8083/doc.html`
- OpenAPI 3 JSON：`http://127.0.0.1:8083/v3/api-docs`
