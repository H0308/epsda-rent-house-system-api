# epsda-common-domain

全站最底层的纯契约与领域模型模块，仅依赖 `jackson-annotations` 与 `provided` 范围的 `lombok`，不引入任何 Spring、Web 或中间件依赖，可被所有公共模块、网关、`*-api` 契约模块及业务微服务安全引入。

## 引入依赖

版本已由根工程父 POM 的 `dependencyManagement` 统一管理：

```xml
<dependency>
    <groupId>org.epsda</groupId>
    <artifactId>epsda-common-domain</artifactId>
</dependency>
```

## 统一响应与分页模型

### `ResultWrapper<T>`

位于 `org.epsda.common.domain.response.ResultWrapper`，采用 Java `record` 定义全站统一接口响应结构 `{ code, message, data }`，其中 `data` 字段标注 `@JsonInclude(JsonInclude.Include.ALWAYS)` 以保证空值键正常输出：

- **`success(...)` 系列方法**：仅允许使用 `ResultCode.SUCCESS`，否则抛出 `IllegalArgumentException`。
- **`fail(...)` 系列方法**：必须传入非 `ResultCode.SUCCESS` 的错误码，支持使用枚举默认提示或自定义错误提示。

### `PageResult<T>`

位于 `org.epsda.common.domain.response.PageResult`，采用 Java `record` 定义全站统一分页响应结构：

| 字段 | 类型 | 说明 |
| :--- | :--- | :--- |
| `pageNum` | `long` | 当前页码（从 `1` 开始） |
| `pageSize` | `long` | 每页条数 |
| `total` | `long` | 符合查询条件的总记录数 |
| `records` | `List<T>` | 当前页数据列表，无记录时传空列表 |

## 枚举定义

### `ResultCode`

位于 `org.epsda.common.domain.enums.ResultCode`，统一维护全站接口响应码：

- **编码规则**：成功码固定为 `00000`；错误码采用 7 位编码，由 `来源标识（A 请求错误 / B 系统错误）+ 3 位 HTTP 状态码 + 3 位细分业务码` 组成。末尾 `000` 为对应 HTTP 状态下的通用错误码，`001` 起按百位分段避免撞码（例如 `auth` 使用 `001-099`，`dict` 使用 `101-199`，`oper_log` 使用 `201-299`）。
- **核心方法**：
  - `httpStatusValue()`：自动解析错误码中间 3 位作为 HTTP 响应状态码（`SUCCESS` 返回 `200`）。
  - `forErrorStatus(int status)`：根据 HTTP 状态值查找对应通用错误码，未登记时 `5xx` 归为 `SYSTEM_ERROR`，其余归为 `INVALID_PARAMETER`。

### `FileType`

位于 `org.epsda.common.domain.enums.FileType`，用于 OSS 文件上传类型校验，当前内置 `IMAGE` 类型（`.jpg`、`.jpeg`、`.png`、`.gif`、`.bmp`、`.webp` 及对应 MIME 类型），提供 `supports(normalizedExtension, normalizedMimeType)` 进行扩展名与 MIME 类型双重校验。

## 公共常量定义

模块内的常量类均采用不可实例化的 Java `record` 定义静态常量：

| 常量类 | 路径 | 涵盖内容 |
| :--- | :--- | :--- |
| `CoreConstants` | `org.epsda.common.domain.constants.CoreConstants` | 标准日期时间格式（`yyyy-MM-dd HH:mm:ss`、`yyyy-MM-dd`、`HH:mm:ss`）、`HMAC_SHA256` 算法名及签名分隔符 `\n` |
| `GatewayConstants` | `org.epsda.common.domain.constants.GatewayConstants` | 网关签名请求头（`X-Gateway-Timestamp`、`X-Gateway-Nonce`、`X-Gateway-Signature`）、过滤器优先级（`AUTH_FILTER_ORDER = -100`、`FILTER_ORDER = 500`）、防重放 Nonce Redis Key 前缀及默认有效期（`300_000L` 毫秒） |
| `AliyunOssConstants` | `org.epsda.common.domain.constants.AliyunOssConstants` | 支持的图片扩展名与 MIME 集合、默认内容类型 `application/octet-stream`、默认文件名 `file` 及 `http://`、`https://` 协议前缀 |
