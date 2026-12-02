# epsda-common-redis

基于 Spring Data Redis（`spring-boot-starter-data-redis`）与 Redisson（`redisson-spring-boot-starter`）封装的公共 Redis 基础模块，通过 Spring Boot 3 自动装配机制（`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`）自动注册 `EpsdaRedisAutoConfiguration`、`RedisAutoProperties`、`RedisService`（默认实现 `RedisServiceImpl`）与 `RedissonLockService`（默认实现 `RedissonLockServiceImpl`）。

本模块负责微服务体系中所有需要跨实例共享的 Redis 基础设施能力（统一 JSON 序列化、常用数据结构操作、非阻塞 SCAN、Lua 原子脚本及分布式锁），不耦合进程内本地缓存，适合网关、鉴权、消息及各业务微服务直接引入。

## 引入依赖

版本已由根工程父 POM 的 `dependencyManagement` 统一管理（其中 Redisson 为兼容 Spring Boot 3.5 的 `3.52.0`），业务微服务直接引入即可，默认传递 `spring-boot-starter-data-redis` 与 `redisson-spring-boot-starter`：

```xml
<dependency>
    <groupId>org.epsda</groupId>
    <artifactId>epsda-common-redis</artifactId>
</dependency>
```

## 自动装配内容与配置接口说明

自动装配类为 `org.epsda.common.redis.config.EpsdaRedisAutoConfiguration`，通过 `@AutoConfiguration(after = RedisAutoConfiguration.class)` 在 Spring Boot 原生 Redis 自动装配之后解析，并受类路径条件 `@ConditionalOnClass({RedisTemplate.class, RedisConnectionFactory.class})` 与总开关 `epsda.redis.enabled` 控制。模块内部共注册了以下三个核心 Bean：

### epsdaRedisTemplate

- 返回类型：`RedisTemplate<String, Object>`（标注 `@Primary`）
- 生效条件：`@ConditionalOnBean(RedisConnectionFactory.class)` 且 `@ConditionalOnMissingBean(name = "epsdaRedisTemplate")`
- 具体作用：Key 与 HashKey 采用 `StringRedisSerializer.UTF_8`，Value 与 HashValue 采用基于 `JsonUtil.copyObjectMapper()` 构建的 `GenericJackson2JsonRedisSerializer`。保持全局统一的时间格式与空值策略，且不写入 `@class` 类型元信息，避免跨微服务 DTO 包名不一致导致的反序列化失败或类型白名单问题。若业务服务自定义了名为 `epsdaRedisTemplate` 的 Bean，本 Bean 会自动退让。

### redisService

- 返回类型：`RedisService`
- 生效条件：`@ConditionalOnBean(name = "epsdaRedisTemplate")` 且 `@ConditionalOnMissingBean(RedisService.class)`
- 具体作用：封装 String、List、Set、ZSet、Hash、通用 Key 操作、游标式 `scanKeys` 与 Lua 原子比较删除 `compareAndDelete`，并基于同一套 `ObjectMapper` 副本实现 `convertValue` 强类型转换，避免重复 JSON 字符串编解码与包装类型自动拆箱 NPE。

### redissonLockService

- 返回类型：`RedissonLockService`
- 生效条件：通过独立静态配置类隔离类路径依赖，需同时满足 `@ConditionalOnClass(RedissonClient.class)`、`epsda.redis.lock-enabled=true`（默认开启）、`@ConditionalOnBean(RedissonClient.class)` 及 `@ConditionalOnMissingBean(RedissonLockService.class)`
- 具体作用：封装基于 Redisson 的可重入分布式锁能力，提供阻塞加锁、带等待超时的 `tryLock`、看门狗自动续期、判空安全释放及 `executeWithLock` / `runWithLock` 模板方法。

## 配置属性说明

### 模块自定义属性（`epsda.redis`）

对应属性类 `org.epsda.common.redis.config.RedisAutoProperties`：

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `epsda.redis.enabled` | `true` | 模块总开关，设为 `false` 时关闭整个 `EpsdaRedisAutoConfiguration` 自动装配 |
| `epsda.redis.lock-enabled` | `true` | 是否自动注册 `RedissonLockService` 分布式锁服务 |

### 联动的 Spring Boot 原生属性（`spring.data.redis`）

Redisson 3.52.0 会自动复用 Spring Boot 原生的 `spring.data.redis.*` 连接配置创建 `RedissonClient` 与连接工厂，常规单机、哨兵、集群模式无需额外维护两套连接信息；如需深度定制 Redisson 线程池或看门狗参数，可再补充 `spring.redis.redisson.config`：

```yaml
spring:
  data:
    redis:
      host: ${REDIS_HOST:127.0.0.1}
      port: ${REDIS_PORT:6379}
      password: ${REDIS_PASSWORD:}
      database: ${REDIS_DATABASE:0}
      timeout: 3000ms

epsda:
  redis:
    enabled: true
    lock-enabled: true
```

## 核心接口说明

### RedisService

位于 `org.epsda.common.redis.service.RedisService`，提供以下分组能力：

| 分组 | 代表方法 | 说明 |
| --- | --- | --- |
| Key 操作 | `expire`、`getExpire`、`hasKey`、`renameKey`、`delete`、`scanKeys` | 包装类型返回值全部做空安全处理；`scanKeys` 基于 Redis 游标分批扫描并限制默认上限，替代阻塞式 `KEYS` |
| String / Object | `setCacheObject`、`setCacheObjectIfAbsent`、`getCacheObject`、`getMultiCacheObject`、`increment`、`decrement` | 支持 `Class<T>` 与 `TypeReference<T>` 强类型反序列化，并暴露 `getRawCacheObject` 与 `convertValue` 供上层缓存模块复用 |
| List / Set / ZSet | `setCacheList`、`getCacheList`、`addSetMembers`、`getCacheSet`、`addZSetMember`、`getCacheZSet`、`getCacheZSetDesc` | 空结果统一返回空集合而非 `null`；ZSet 查询保留 `LinkedHashSet` 有序性 |
| Hash | `setCacheMap`、`setCacheMapValue`、`deleteCacheMapValue`、`getCacheMap`、`getCacheMapValue`、`getMultiCacheMapValue` | 所有读取入口均通过 `ObjectMapper.convertValue` 转为目标类型，避免返回 `LinkedHashMap` 强转异常 |
| Lua 与底层访问 | `compareAndDelete`、`executeScript`、`getRedisTemplate` | `compareAndDelete` 与 `setCacheObject` 共享同一序列化器；保留 `getRedisTemplate()` 供流水线等高级场景使用 |

### RedissonLockService

位于 `org.epsda.common.redis.service.RedissonLockService`，推荐优先使用带等待超时的模板方法，防止长时间阻塞或遗漏解锁：

| 方法签名 | 说明 |
| --- | --- |
| `executeWithLock(lockKey, waitTime, timeUnit, supplier)` | 等待超时内加锁并启用看门狗续期，执行有返回值业务并在 `finally` 中自动释放；获取锁失败抛出 `IllegalStateException` |
| `executeWithLock(lockKey, waitTime, leaseTime, timeUnit, supplier)` | 同上，可显式指定租约时长（`leaseTime <= 0` 时启用看门狗续期） |
| `runWithLock(lockKey, waitTime, timeUnit, runnable)` | 尝试加锁执行无返回值业务，未获取到锁返回 `false` 而非抛异常 |
| `tryLock(lockKey, waitTime, [leaseTime,] timeUnit)` | 手动尝试加锁，超时或线程中断返回 `null`（自动恢复中断标志），成功后需配合 `finally` 调用 `releaseLock` |
| `acquire(lockKey[, leaseTime, timeUnit])` | 阻塞加锁，需在成功后立即进入 `try-finally` 调用 `releaseLock` |
| `releaseLock(RLock lock)` | 判空且仅当当前线程持有该锁时释放，避免误释或 NPE |
