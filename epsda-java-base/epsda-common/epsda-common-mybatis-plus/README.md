# epsda-common-mybatis-plus

基于 MyBatis Plus 3.5.14（`mybatis-plus-spring-boot3-starter` 与 `mybatis-plus-jsqlparser`）封装的持久层基础设施模块，通过 Spring Boot 3 自动装配机制（`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`）自动注册 `MybatisPlusAutoConfiguration`。

本模块提供防全表更新与删除拦截、MySQL 分页插件、统一审计基类以及审计时间与当前操作人自动填充能力。

## 引入依赖

版本已由根工程父 POM 的 `dependencyManagement` 统一管理，需要访问数据库的业务微服务直接引入即可：

```xml
<dependency>
    <groupId>org.epsda</groupId>
    <artifactId>epsda-common-mybatis-plus</artifactId>
</dependency>
```

## 自动装配内容

自动装配类 `org.epsda.common.mybatisplus.config.MybatisPlusAutoConfiguration` 注册了以下两个核心 Bean，均标注 `@ConditionalOnMissingBean` 以支持业务服务覆写：

- **`mybatisPlusInterceptor`（`MybatisPlusInterceptor`）**：依次挂载 `BlockAttackInnerInterceptor`（拦截无条件的恶意全表更新与删除）与 `PaginationInnerInterceptor(DbType.MYSQL)`（单页最大查询条数限制为 `MybatisPlusConstants.DEFAULT_MAX_PAGE_LIMIT = 1000L`）。
- **`auditTimeAndAuditorMetaObjectHandler`（`MetaObjectHandler`）**：注册 `AuditTimeAndAuditorMetaObjectHandler`，在插入时自动填充 `createTime`、`createUserId`，在更新（含单条逻辑删除 `deleteById`）时自动填充 `updateTime`、`updateUserId`。获取当前操作人 ID 时，优先调用可选注入的 `CurrentAuditorProvider`（例如由 `epsda-common-security` 按多账号体系实现）；未注入时回退读取 Sa-Token 默认 `StpUtil.getLoginIdDefaultNull()`，无请求上下文或未登录时填充 `null`。

## 核心类与常量说明

| 组件 | 路径 | 说明 |
| :--- | :--- | :--- |
| `BaseAuditEntity` | `org.epsda.common.mybatisplus.entity.BaseAuditEntity` | 抽象审计实体基类，统一声明 `id`、`createTime`（`FieldFill.INSERT`）、`createUserId`（`FieldFill.INSERT`）、`updateTime`（`FieldFill.UPDATE`）、`updateUserId`（`FieldFill.UPDATE`）与 `deleted`（`Long`），不在基类中硬编码 `@TableId` 与 `@TableLogic` |
| `CurrentAuditorProvider` | `org.epsda.common.mybatisplus.handler.CurrentAuditorProvider` | 函数式接口，供安全模块按实际多账号体系提供当前操作人数字 ID |
| `MybatisPlusConstants` | `org.epsda.common.mybatisplus.constants.MybatisPlusConstants` | 提供审计字段名常量、`NOT_DELETED = 0L`、批量虚拟删除片段 `LOGIC_DELETE_SET_SQL = "deleted = id"` 及分页上限常量 `DEFAULT_MAX_PAGE_LIMIT = 1000L` |

## 全局 YAML 配置与使用约束

业务微服务应在 `bootstrap.yml` 中按以下全局配置统一管理表前缀、雪花主键与 `deleted = id` 虚拟删除规则，避免在实体类上分散硬编码注解：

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

使用时的核心约束：

- 业务实体统一继承 `BaseAuditEntity` 并配合 `@EqualsAndHashCode(callSuper = true)`，仅在表名与驼峰下划线映射规则不一致时标注 `@TableName(value = "xxx", keepGlobalPrefix = true)`。
- 单条数据逻辑删除应调用 `mapper.deleteById(entity)` 以触发 `updateFill` 记录更新人与更新时间。
- 按条件批量逻辑删除时，由于全局 `logic-delete-value: id` 仅对 `delete*` 系列方法生效，对 `update` 方法不会自动改写 `deleted` 列，需通过 `mapper.update(new Entity(), wrapper.setSql(MybatisPlusConstants.LOGIC_DELETE_SET_SQL))` 显式置为 `deleted = id` 并同步触发审计字段填充。
