package org.epsda.common.redis.service;

import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Created with IntelliJ IDEA.
 * Description: 通用 Redis 操作服务接口，定义空安全 Key 操作、常用数据结构读写、SCAN 扫描、Lua 脚本与类型转换能力
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 16:50
 * Package Name: org.epsda.common.redis.service
 * Project Name: epsda-java-base
 */
public interface RedisService {

    /**
     * 获取底层 {@link RedisTemplate}，供需要流水线或扩展命令的场景使用
     *
     * @return 底层 {@link RedisTemplate}
     */
    RedisTemplate<String, Object> getRedisTemplate();

    // ==================== 通用 Key 操作 ====================

    /**
     * 设置 Key 过期时间
     *
     * @param key      Redis 键
     * @param timeout  过期时间
     * @param timeUnit 时间单位
     * @return 设置成功返回 {@code true}，否则返回 {@code false}
     */
    boolean expire(String key, long timeout, TimeUnit timeUnit);

    /**
     * 获取 Key 剩余有效时间（按指定时间单位）
     *
     * @param key      Redis 键
     * @param timeUnit 目标时间单位
     * @return 剩余有效时间；Key 不存在返回 {@code -2}，未设置过期时间返回 {@code -1}
     */
    long getExpire(String key, TimeUnit timeUnit);

    /**
     * 判断 Key 是否存在
     *
     * @param key Redis 键
     * @return 存在返回 {@code true}，否则返回 {@code false}
     */
    boolean hasKey(String key);

    /**
     * 重命名 Key
     *
     * @param oldKey 原键名
     * @param newKey 新键名
     */
    void renameKey(String oldKey, String newKey);

    /**
     * 删除单个 Key
     *
     * @param key Redis 键
     * @return 删除成功返回 {@code true}，否则返回 {@code false}
     */
    boolean delete(String key);

    /**
     * 批量删除多个 Key
     *
     * @param keys Redis 键集合
     * @return 实际删除的键数量
     */
    long delete(Collection<String> keys);

    /**
     * 使用游标方式（SCAN）按模式扫描匹配的 Key，避免阻塞 Redis 主线程
     *
     * @param pattern 键匹配模式（如 {@code user:profile:*}）
     * @return 匹配的键集合（默认最多返回 10000 条）
     */
    Set<String> scanKeys(String pattern);

    /**
     * 使用游标方式（SCAN）按模式扫描匹配的 Key，支持指定单批数量与最大返回条数
     *
     * @param pattern 键匹配模式
     * @param count   每次 SCAN 建议返回条数（小于等于 0 时使用默认值）
     * @param maxSize 最大收集条数上限（小于等于 0 时使用默认值）
     * @return 匹配的键集合
     */
    Set<String> scanKeys(String pattern, long count, int maxSize);

    // ==================== String / Object 操作 ====================

    /**
     * 缓存对象数据（无过期时间）
     *
     * @param key   Redis 键
     * @param value 缓存值
     * @param <T>   值类型
     */
    <T> void setCacheObject(String key, T value);

    /**
     * 缓存对象数据并设置过期时间
     *
     * @param key      Redis 键
     * @param value    缓存值
     * @param timeout  过期时间
     * @param timeUnit 时间单位
     * @param <T>      值类型
     */
    <T> void setCacheObject(String key, T value, long timeout, TimeUnit timeUnit);

    /**
     * 仅在 Key 不存在时写入缓存对象（SETNX）
     *
     * @param key   Redis 键
     * @param value 缓存值
     * @param <T>   值类型
     * @return 写入成功返回 {@code true}，Key 已存在返回 {@code false}
     */
    <T> boolean setCacheObjectIfAbsent(String key, T value);

    /**
     * 仅在 Key 不存在时写入缓存对象并设置过期时间
     *
     * @param key      Redis 键
     * @param value    缓存值
     * @param timeout  过期时间
     * @param timeUnit 时间单位
     * @param <T>      值类型
     * @return 写入成功返回 {@code true}，Key 已存在返回 {@code false}
     */
    <T> boolean setCacheObjectIfAbsent(String key, T value, long timeout, TimeUnit timeUnit);

    /**
     * 获取 Redis 中未做二次类型转换的原始反序列化对象
     * <p>供两级缓存空值占位识别等基础设施组件使用。</p>
     *
     * @param key Redis 键
     * @return 原始反序列化对象，不存在时返回 {@code null}
     */
    Object getRawCacheObject(String key);

    /**
     * 获取缓存对象并转换为指定类型
     *
     * @param key   Redis 键
     * @param clazz 目标类型
     * @param <T>   目标对象类型
     * @return 目标对象，不存在时返回 {@code null}
     */
    <T> T getCacheObject(String key, Class<T> clazz);

    /**
     * 获取缓存对象并转换为复杂泛型类型
     *
     * @param key           Redis 键
     * @param typeReference 目标泛型引用
     * @param <T>           目标对象类型
     * @return 目标对象，不存在时返回 {@code null}
     */
    <T> T getCacheObject(String key, TypeReference<T> typeReference);

    /**
     * 批量获取多个 Key 对应的缓存对象，结果顺序与传入 Key 顺序一致（未命中位置为 {@code null}）
     *
     * @param keys  Redis 键集合
     * @param clazz 元素目标类型
     * @param <T>   元素类型
     * @return 缓存对象列表
     */
    <T> List<T> getMultiCacheObject(Collection<String> keys, Class<T> clazz);

    /**
     * 原子自增 1
     *
     * @param key Redis 键
     * @return 自增后的值
     */
    long increment(String key);

    /**
     * 原子按指定步长自增
     *
     * @param key   Redis 键
     * @param delta 步长
     * @return 自增后的值
     */
    long increment(String key, long delta);

    /**
     * 原子自减 1
     *
     * @param key Redis 键
     * @return 自减后的值
     */
    long decrement(String key);

    /**
     * 原子按指定步长自减
     *
     * @param key   Redis 键
     * @param delta 步长
     * @return 自减后的值
     */
    long decrement(String key, long delta);

    // ==================== List 操作 ====================

    /**
     * 批量从右侧追加列表元素，保持原有顺序
     *
     * @param key      Redis 键
     * @param dataList 待追加元素列表
     * @param <T>      元素类型
     * @return 追加后列表总长度
     */
    <T> long setCacheList(String key, List<T> dataList);

    /**
     * 从列表左侧插入单个元素
     *
     * @param key   Redis 键
     * @param value 元素值
     * @param <T>   元素类型
     * @return 插入后列表长度
     */
    <T> long leftPushForList(String key, T value);

    /**
     * 从列表右侧插入单个元素
     *
     * @param key   Redis 键
     * @param value 元素值
     * @param <T>   元素类型
     * @return 插入后列表长度
     */
    <T> long rightPushForList(String key, T value);

    /**
     * 从列表左侧弹出并反序列化第一个元素
     *
     * @param key   Redis 键
     * @param clazz 目标类型
     * @param <T>   元素类型
     * @return 弹出的元素，列表为空时返回 {@code null}
     */
    <T> T leftPopForList(String key, Class<T> clazz);

    /**
     * 从列表右侧弹出并反序列化最后一个元素
     *
     * @param key   Redis 键
     * @param clazz 目标类型
     * @param <T>   元素类型
     * @return 弹出的元素，列表为空时返回 {@code null}
     */
    <T> T rightPopForList(String key, Class<T> clazz);

    /**
     * 移除列表中第一个匹配的元素
     *
     * @param key   Redis 键
     * @param value 目标元素值
     * @param <T>   元素类型
     * @return 实际移除的元素数量
     */
    <T> long removeFirstFromList(String key, T value);

    /**
     * 移除列表中所有匹配的元素
     *
     * @param key   Redis 键
     * @param value 目标元素值
     * @param <T>   元素类型
     * @return 实际移除的元素数量
     */
    <T> long removeAllFromList(String key, T value);

    /**
     * 清空指定列表中的所有元素
     *
     * @param key Redis 键
     */
    void clearList(String key);

    /**
     * 修改列表指定下标处的元素值
     *
     * @param key      Redis 键
     * @param index    元素下标
     * @param newValue 新值
     * @param <T>      元素类型
     */
    <T> void setListElementAtIndex(String key, long index, T newValue);

    /**
     * 获取完整列表并反序列化为强类型 {@link List}
     *
     * @param key   Redis 键
     * @param clazz 元素类型
     * @param <T>   元素类型
     * @return 元素列表，不存在时返回空列表
     */
    <T> List<T> getCacheList(String key, Class<T> clazz);

    /**
     * 获取完整列表并反序列化为复杂泛型 {@link List}
     *
     * @param key           Redis 键
     * @param typeReference 列表泛型引用
     * @param <T>           元素类型
     * @return 元素列表，不存在时返回空列表
     */
    <T> List<T> getCacheList(String key, TypeReference<List<T>> typeReference);

    /**
     * 按范围获取列表并反序列化为强类型 {@link List}
     *
     * @param key   Redis 键
     * @param start 起始下标
     * @param end   结束下标（{@code -1} 表示末尾）
     * @param clazz 元素类型
     * @param <T>   元素类型
     * @return 元素列表，不存在时返回空列表
     */
    <T> List<T> getCacheListByRange(String key, long start, long end, Class<T> clazz);

    /**
     * 按范围获取列表并反序列化为复杂泛型 {@link List}
     *
     * @param key           Redis 键
     * @param start         起始下标
     * @param end           结束下标
     * @param typeReference 列表泛型引用
     * @param <T>           元素类型
     * @return 元素列表，不存在时返回空列表
     */
    <T> List<T> getCacheListByRange(
            String key,
            long start,
            long end,
            TypeReference<List<T>> typeReference);

    /**
     * 获取列表长度
     *
     * @param key Redis 键
     * @return 列表长度
     */
    long getCacheListSize(String key);

    // ==================== Set 操作 ====================

    /**
     * 向 Set 中添加一个或多个元素
     *
     * @param key     Redis 键
     * @param members 元素数组
     * @return 实际新增的元素数量
     */
    long addSetMembers(String key, Object... members);

    /**
     * 从 Set 中移除一个或多个元素
     *
     * @param key     Redis 键
     * @param members 待移除元素数组
     * @return 实际移除的元素数量
     */
    long removeSetMembers(String key, Object... members);

    /**
     * 判断元素是否存在于 Set 中
     *
     * @param key    Redis 键
     * @param member 元素值
     * @return 存在返回 {@code true}，否则返回 {@code false}
     */
    boolean isSetMember(String key, Object member);

    /**
     * 获取 Set 中所有元素并反序列化为强类型 {@link Set}
     *
     * @param key   Redis 键
     * @param clazz 元素类型
     * @param <T>   元素类型
     * @return 元素集合，不存在时返回空集合
     */
    <T> Set<T> getCacheSet(String key, Class<T> clazz);

    /**
     * 获取 Set 中所有元素并反序列化为复杂泛型 {@link Set}
     *
     * @param key           Redis 键
     * @param typeReference 集合泛型引用
     * @param <T>           元素类型
     * @return 元素集合，不存在时返回空集合
     */
    <T> Set<T> getCacheSet(String key, TypeReference<Set<T>> typeReference);

    // ==================== ZSet 操作 ====================

    /**
     * 向 ZSet 中添加元素并设置分值
     *
     * @param key   Redis 键
     * @param value 元素值
     * @param score 排序分值
     * @return 新增成功返回 {@code true}，仅更新分值或失败返回 {@code false}
     */
    boolean addZSetMember(String key, Object value, double score);

    /**
     * 从 ZSet 中移除一个或多个元素
     *
     * @param key    Redis 键
     * @param values 待移除元素数组
     * @return 实际移除的元素数量
     */
    long removeZSetMembers(String key, Object... values);

    /**
     * 按分值区间移除 ZSet 元素
     *
     * @param key      Redis 键
     * @param minScore 最小分值（包含）
     * @param maxScore 最大分值（包含）
     * @return 实际移除的元素数量
     */
    long removeZSetByScore(String key, double minScore, double maxScore);

    /**
     * 按分值升序获取全部 ZSet 元素
     *
     * @param key   Redis 键
     * @param clazz 元素类型
     * @param <T>   元素类型
     * @return 保持升序的有序集合，不存在时返回空集合
     */
    <T> Set<T> getCacheZSet(String key, Class<T> clazz);

    /**
     * 按分值升序获取全部 ZSet 元素（支持复杂泛型）
     *
     * @param key           Redis 键
     * @param typeReference 有序集合泛型引用
     * @param <T>           元素类型
     * @return 保持升序的有序集合，不存在时返回空集合
     */
    <T> Set<T> getCacheZSet(String key, TypeReference<LinkedHashSet<T>> typeReference);

    /**
     * 按分值降序获取全部 ZSet 元素
     *
     * @param key   Redis 键
     * @param clazz 元素类型
     * @param <T>   元素类型
     * @return 保持降序的有序集合，不存在时返回空集合
     */
    <T> Set<T> getCacheZSetDesc(String key, Class<T> clazz);

    /**
     * 按分值降序获取全部 ZSet 元素（支持复杂泛型）
     *
     * @param key           Redis 键
     * @param typeReference 有序集合泛型引用
     * @param <T>           元素类型
     * @return 保持降序的有序集合，不存在时返回空集合
     */
    <T> Set<T> getCacheZSetDesc(String key, TypeReference<LinkedHashSet<T>> typeReference);

    // ==================== Hash 操作 ====================

    /**
     * 批量写入 Hash 数据
     *
     * @param key     Redis 键
     * @param dataMap 键值对映射
     * @param <T>     值类型
     */
    <T> void setCacheMap(String key, Map<String, T> dataMap);

    /**
     * 向 Hash 中写入单个字段
     *
     * @param key     Redis 键
     * @param hashKey Hash 字段名
     * @param value   字段值
     * @param <T>     值类型
     */
    <T> void setCacheMapValue(String key, String hashKey, T value);

    /**
     * 删除 Hash 中的一个或多个字段
     *
     * @param key      Redis 键
     * @param hashKeys Hash 字段名数组
     * @return 实际删除的字段数量
     */
    long deleteCacheMapValue(String key, Object... hashKeys);

    /**
     * 获取整个 Hash 并转换为强类型 {@link Map}
     *
     * @param key        Redis 键
     * @param valueClass 值类型
     * @param <T>        值类型
     * @return Hash 映射，不存在时返回空 Map
     */
    <T> Map<String, T> getCacheMap(String key, Class<T> valueClass);

    /**
     * 获取整个 Hash 并转换为复杂泛型 {@link Map}
     *
     * @param key           Redis 键
     * @param typeReference Map 泛型引用
     * @param <T>           值类型
     * @return Hash 映射，不存在时返回空 Map
     */
    <T> Map<String, T> getCacheMap(String key, TypeReference<Map<String, T>> typeReference);

    /**
     * 获取 Hash 中的单个字段值并转换为指定类型
     *
     * @param key     Redis 键
     * @param hashKey Hash 字段名
     * @param clazz   目标类型
     * @param <T>     目标类型
     * @return 字段值，不存在时返回 {@code null}
     */
    <T> T getCacheMapValue(String key, String hashKey, Class<T> clazz);

    /**
     * 获取 Hash 中的单个字段值并转换为复杂泛型类型
     *
     * @param key           Redis 键
     * @param hashKey       Hash 字段名
     * @param typeReference 目标泛型引用
     * @param <T>           目标类型
     * @return 字段值，不存在时返回 {@code null}
     */
    <T> T getCacheMapValue(String key, String hashKey, TypeReference<T> typeReference);

    /**
     * 批量获取 Hash 中的多个字段值
     *
     * @param key      Redis 键
     * @param hashKeys Hash 字段名集合
     * @param clazz    值类型
     * @param <T>      值类型
     * @return 字段值列表（顺序与 {@code hashKeys} 一致，未命中位置为 {@code null}）
     */
    <T> List<T> getMultiCacheMapValue(String key, Collection<String> hashKeys, Class<T> clazz);

    /**
     * 批量获取 Hash 中的多个字段值（支持复杂泛型）
     *
     * @param key           Redis 键
     * @param hashKeys      Hash 字段名集合
     * @param typeReference 列表泛型引用
     * @param <T>           值类型
     * @return 字段值列表
     */
    <T> List<T> getMultiCacheMapValue(
            String key,
            Collection<String> hashKeys,
            TypeReference<List<T>> typeReference);

    // ==================== Lua 脚本与类型转换 ====================

    /**
     * 原子比较并删除指定 Key（Compare And Delete）
     * <p>与 {@link #setCacheObject} / {@link #setCacheObjectIfAbsent} 使用同一套序列化器配套生效，
     * 仅当当前存储值与期望值一致时才删除 Key。</p>
     *
     * @param key           Redis 键
     * @param expectedValue 期望比对的值
     * @return 比对成功并完成删除返回 {@code true}，否则返回 {@code false}
     */
    boolean compareAndDelete(String key, Object expectedValue);

    /**
     * 执行自定义 Lua 脚本
     *
     * @param script 脚本对象
     * @param keys   KEYS 参数列表
     * @param args   ARGV 参数数组
     * @param <T>    脚本返回值类型
     * @return 执行结果
     */
    <T> T executeScript(RedisScript<T> script, List<String> keys, Object... args);

    /**
     * 使用与 RedisTemplate 一致的序列化规则将原始反序列化对象转换为指定类型
     *
     * @param raw   原始对象
     * @param clazz 目标类型
     * @param <T>   目标对象类型
     * @return 转换后的对象，{@code raw} 为 {@code null} 时返回 {@code null}
     */
    <T> T convertValue(Object raw, Class<T> clazz);

    /**
     * 使用与 RedisTemplate 一致的序列化规则将原始反序列化对象转换为复杂泛型类型
     *
     * @param raw           原始对象
     * @param typeReference 目标泛型引用
     * @param <T>           目标对象类型
     * @return 转换后的对象，{@code raw} 为 {@code null} 时返回 {@code null}
     */
    <T> T convertValue(Object raw, TypeReference<T> typeReference);
}
