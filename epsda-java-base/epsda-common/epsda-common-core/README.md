# epsda-common-core

公共核心工具与基础配置模块，依赖 `epsda-common-domain`、`spring-boot-starter-json`、`lombok` 与 `mapstruct`，并通过 Spring Boot 3 自动装配机制（`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`）自动注册 `ThreadPoolAutoConfiguration`。

本模块提供全站统一的 Jackson JSON 序列化工具、HMAC-SHA256 动态签名与常量时间验签工具、UTC 时间戳推算工具、MapStruct 全局映射配置以及公共异步任务线程池。

## 引入依赖

版本已由根工程父 POM 的 `dependencyManagement` 统一管理，业务微服务或网关直接引入即可：

```xml
<dependency>
    <groupId>org.epsda</groupId>
    <artifactId>epsda-common-core</artifactId>
</dependency>
```

## 自动装配与配置属性

### 公共异步任务线程池（`ThreadPoolAutoConfiguration`）

自动装配类为 `org.epsda.common.core.config.ThreadPoolAutoConfiguration`，标注 `@AutoConfiguration` 与 `@EnableAsync`，注册了名为 `threadPoolTaskExecutor` 的 `ThreadPoolTaskExecutor` Bean。

该 Bean 显式标注 `@Bean(defaultCandidate = false)`，不会与 Spring 原生默认异步线程池冲突；业务代码需按名称显式指定（例如 `@Async("threadPoolTaskExecutor")` 或 `@Qualifier("threadPoolTaskExecutor")`）来使用该线程池。应用关闭时默认开启 `waitForTasksToCompleteOnShutdown = true` 以保障任务优雅停机。

### 线程池配置属性（`epsda.thread-pool`）

对应配置属性类 `org.epsda.common.core.config.ThreadPoolProperties`：

| 配置项 | 默认值 | 说明 |
| :--- | :--- | :--- |
| `epsda.thread-pool.core-pool-size` | `5` | 核心线程数 |
| `epsda.thread-pool.max-pool-size` | `100` | 最大线程数 |
| `epsda.thread-pool.queue-capacity` | `100` | 等待队列容量 |
| `epsda.thread-pool.keep-alive-seconds` | `60` | 超出核心线程数的空闲线程存活时间（秒） |
| `epsda.thread-pool.thread-name-prefix` | `epsda-async-` | 线程名称前缀 |
| `epsda.thread-pool.rejection-policy` | `ABORT` | 拒绝策略，可选 `ABORT`、`CALLER_RUNS`、`DISCARD`、`DISCARD_OLDEST` |
| `epsda.thread-pool.await-termination-seconds` | `30` | 应用关闭时等待任务完成的超时时间（秒） |

## 核心组件与工具类

### `MapStructConfig`

位于 `org.epsda.common.core.config.MapStructConfig`，为全站 MapStruct 转换器提供统一 `@MapperConfig`，业务转换器只需标注 `@Mapper(config = MapStructConfig.class)` 即可复用以下策略：

- `componentModel = SPRING`：生成 Spring Bean，支持直接注入。
- `injectionStrategy = CONSTRUCTOR`：采用构造器注入。
- `unmappedTargetPolicy = IGNORE`：忽略目标对象中未映射字段（如公共审计字段）。
- `typeConversionPolicy = WARN`：存在有损隐式类型转换时在编译期发出警告。
- `nullValuePropertyMappingStrategy = IGNORE`：增量更新时忽略源对象中的 `null` 属性。
- `nullValueIterableMappingStrategy = RETURN_DEFAULT` 与 `nullValueMapMappingStrategy = RETURN_DEFAULT`：集合与 Map 入参为 `null` 时返回空集合或空 Map。

### `JsonUtil`

位于 `org.epsda.common.core.utils.JsonUtil`，基于 Jackson `JsonMapper` 封装，统一配置日期时间格式（`yyyy-MM-dd HH:mm:ss`、`yyyy-MM-dd`、`HH:mm:ss`）、忽略未知属性、忽略 `null` 属性且不写入 `@class` 类型元信息：

| 方法 | 说明 |
| :--- | :--- |
| `copyObjectMapper()` | 返回与全局序列化规则一致的独立 `ObjectMapper` 副本，供 Redis、MQ 等组件安全复用 |
| `toJson` / `toPrettyJson` | 将对象序列化为紧凑或格式化 JSON 字符串（`String` 入参直接原样返回） |
| `fromJson(json, Class<T>)` | 反序列化为指定非泛型对象 |
| `fromJson(json, TypeReference<T>)` | 反序列化为嵌套泛型对象，保留完整编译期泛型信息 |
| `fromJson(json, JavaType)` / `fromJson(json, Class<?>, Class<?>...)` | 按 `JavaType` 或运行期参数化泛型类型反序列化 |
| `fromJsonToList` / `fromJsonToMap` | 反序列化为强类型 `List<T>` 与有序 `LinkedHashMap<K, V>` |

### `HmacSignUtil`

位于 `org.epsda.common.core.utils.HmacSignUtil`，供网关与下游安全模块共用的 HMAC-SHA256 动态签名工具：

- `buildSignPayload(timestamp, nonce, method, path)`：按 `\n` 分隔符固定拼接待签名原文。
- `sign(payload, secret)`：使用 `HmacSHA256` 计算签名并返回 64 位小写十六进制字符串。
- `verify(payload, secret, signature)`：基于 `MessageDigest.isEqual` 执行常量时间比较，防止计时攻击。

### `TimestampUtil`

位于 `org.epsda.common.core.utils.TimestampUtil`，基于 UTC 日历推算 Unix 时间戳，提供当前秒/毫秒获取（`getCurrentSeconds`、`getCurrentMillis`）、向后推算秒/天/自然月/自然年时间戳（`getSecondsLater*`、`getDaysLater*`、`getMonthsLater*`、`getYearsLater*`）以及溢出安全的差值计算（`differenceInSeconds`、`differenceInMillis`）。未来时间偏移量为负数时抛出 `IllegalArgumentException`。
