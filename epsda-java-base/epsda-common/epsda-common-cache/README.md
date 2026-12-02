# epsda-common-cache

基于 Caffeine（一级本地缓存）与 `epsda-common-redis`（二级分布式缓存）封装的公共两级缓存模块，通过 Spring Boot 3 自动装配机制（`META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`）自动注册 `TwoLevelCacheAutoConfiguration`、`TwoLevelCacheProperties`、`epsdaLocalCache` 与 `TwoLevelCacheService`（默认实现 `TwoLevelCacheServiceImpl`）。

本模块适用于业务微服务中读多写少的热点数据（如字典、行政区划、系统配置与高频查询元数据），同时支持按条目动态控制本地过期时间与空值占位防缓存穿透。网关、鉴权等仅需共享 Redis 能力的模块无需引入本模块。

## 引入依赖

版本已由根工程父 POM 的 `dependencyManagement` 统一管理。业务微服务引入本模块后会自动传递依赖 `epsda-common-redis` 与 Caffeine：

```xml
<dependency>
    <groupId>org.epsda</groupId>
    <artifactId>epsda-common-cache</artifactId>
</dependency>
```

## 自动装配内容与配置接口说明

自动装配类为 `org.epsda.common.cache.config.TwoLevelCacheAutoConfiguration`，通过 `@AutoConfiguration(after = EpsdaRedisAutoConfiguration.class)` 在 Redis 自动装配之后解析，并受 `@ConditionalOnClass({Caffeine.class, RedisService.class})` 与开关 `epsda.cache.enabled` 控制：

### epsdaLocalCache

- 返回类型：`Cache<String, LocalCacheEntry>`
- 生效条件：`@ConditionalOnMissingBean(name = "epsdaLocalCache")`
- 具体作用：基于 Caffeine 的 `Expiry` 接口实现按条目独立过期的本地缓存（写入和更新按条目 TTL 计时，读取不延长过期时间）。同时借助 `LocalCacheEntry` 包装对象支持空值占位存储，避免直接写入 `null` 触发 `NullPointerException`。

### twoLevelCacheService

- 返回类型：`TwoLevelCacheService`
- 生效条件：`@ConditionalOnBean(RedisService.class)` 且 `@ConditionalOnMissingBean(TwoLevelCacheService.class)`
- 具体作用：向业务层暴露面向对象注入的两级缓存门面，封装两级读取、未命中回源加载、动态 TTL 回填、空值占位防穿透及缓存失效逻辑。

## 配置属性说明

对应属性类 `org.epsda.common.cache.config.TwoLevelCacheProperties`，所有配置均提供开箱即用的默认值，业务微服务仅在需要调整容量或过期策略时再显式覆盖：

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `epsda.cache.enabled` | `true` | 两级缓存模块总开关 |
| `epsda.cache.local.initial-capacity` | `100` | Caffeine 本地缓存初始容量 |
| `epsda.cache.local.maximum-size` | `10000` | Caffeine 本地缓存最大条目数 |
| `epsda.cache.local.default-ttl` | `5m` | 本地一级缓存默认写入过期时长 |
| `epsda.cache.local.record-stats` | `false` | 是否开启 Caffeine 命中率与淘汰统计 |
| `epsda.cache.null-value.enabled` | `true` | `getOrLoad` 回源返回 `null` 时，默认是否写入空值占位防止缓存穿透 |
| `epsda.cache.null-value.ttl` | `60s` | 空值占位在 L1 与 L2 中的默认短过期时长 |

业务微服务配置示例：

```yaml
epsda:
  cache:
    enabled: true
    local:
      initial-capacity: 200
      maximum-size: 20000
      default-ttl: 3m
      record-stats: false
    null-value:
      enabled: true
      ttl: 60s
```

## 核心接口说明（`TwoLevelCacheService`）

| 方法分组 | 代表方法 | 执行逻辑说明 |
| --- | --- | --- |
| 两级读取 | `get(key, Class<T>)`、`get(key, TypeReference<T>)` | 先查 L1 Caffeine；未命中则查 L2 Redis，命中后按 `min(默认 L1 TTL, Redis 剩余 TTL)` 回填 L1，避免本地缓存存活超过 Redis 有效期 |
| 回源加载 | `getOrLoad(key, Class/TypeReference, [l1Ttl,] l2Ttl, [cacheNull,] loader)` | 标准 Cache-Aside 流程（L1 -> L2 -> `loader` 回源 -> 回写 L2 与 L1）；当回源返回 `null` 且启用 `cacheNull` 时，向 L2 写入保留标记 `__EPSDA_CACHE_NULL__`、向 L1 写入空值条目并设置短 TTL |
| 两级写入 | `put(key, value, [l1Ttl,] l2Ttl)`、`put(key, value, timeout, unit)`、`putNull(key[, ttl])` | 先写 L2 Redis 再写 L1 Caffeine，保证 L1 TTL 不超过 L2；`putNull` 用于手动写入空值占位 |
| 本地操作 | `getLocal`、`putLocal`、`evictLocal`、`clearLocal`、`getLocalStats` | 仅操作当前 JVM 实例的 Caffeine 本地缓存，不影响 Redis |
| 两级失效 | `evict(key)`、`evict(keys)` | 先删除 L2 Redis 再失效 L1 Caffeine |

## 使用约定与注意事项

1. 本模块未引入跨实例本地缓存广播同步机制。在多节点集群部署下，若节点 A 执行 `evict` 或 `put`，其他节点的 Caffeine 仍会在其 L1 过期前保留旧值，因此请将 `epsda.cache.local.default-ttl` 控制在业务可容忍的最终一致窗口内，强一致数据请直接使用 `RedisService`。
2. 针对同一个缓存 Key，建议保持写入与读取的 Java 类型或泛型结构一致；从本地缓存取出的集合或可变对象引用请勿直接原地修改，以免污染当前实例的本地缓存。
3. 当数据库新增一条先前因防穿透被写入空值占位的记录时，业务侧应在写入成功后调用 `evict(key)` 或 `put(key, ...)`，以便立即清除空值占位。
