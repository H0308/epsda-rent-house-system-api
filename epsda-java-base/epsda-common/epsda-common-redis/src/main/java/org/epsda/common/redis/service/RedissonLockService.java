package org.epsda.common.redis.service;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Created with IntelliJ IDEA.
 * Description: 基于 Redisson 的分布式锁服务接口，定义看门狗续期加锁、超时尝试加锁与模板化安全释放契约
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 16:50
 * Package Name: org.epsda.common.redis.service
 * Project Name: epsda-java-base
 */
public interface RedissonLockService {

    /**
     * 获取底层 {@link RedissonClient}，供读写锁、公平锁、信号量等高级并发原语使用
     *
     * @return {@link RedissonClient}
     */
    RedissonClient getRedissonClient();

    /**
     * 阻塞获取分布式锁并启用看门狗自动续期
     * <p>调用方必须在获取成功后立即进入 {@code try} 块，并在 {@code finally} 中调用 {@link #releaseLock(RLock)}。</p>
     *
     * @param lockKey 锁的唯一键（建议包含业务模块前缀与资源标识）
     * @return 已持有的 {@link RLock} 实例
     */
    RLock acquire(String lockKey);

    /**
     * 阻塞获取分布式锁并指定租约时间
     * <p>当 {@code leaseTime <= 0} 时启用 Redisson 看门狗自动续期；当 {@code leaseTime > 0} 时到期自动释放且不续期。</p>
     *
     * @param lockKey   锁的唯一键
     * @param leaseTime 锁持有超时时间（小于等于 0 表示启用看门狗自动续期）
     * @param timeUnit  时间单位
     * @return 已持有的 {@link RLock} 实例
     */
    RLock acquire(String lockKey, long leaseTime, TimeUnit timeUnit);

    /**
     * 在指定等待时间内尝试获取分布式锁，并启用看门狗自动续期
     *
     * @param lockKey  锁的唯一键
     * @param waitTime 最大等待时间
     * @param timeUnit 时间单位
     * @return 加锁成功返回 {@link RLock} 实例，超时或被中断返回 {@code null}
     */
    RLock tryLock(String lockKey, long waitTime, TimeUnit timeUnit);

    /**
     * 在指定等待时间内尝试获取分布式锁，并可指定锁租约时间
     *
     * @param lockKey   锁的唯一键
     * @param waitTime  最大等待时间
     * @param leaseTime 锁持有超时时间（小于等于 0 表示启用看门狗自动续期）
     * @param timeUnit  时间单位
     * @return 加锁成功返回 {@link RLock} 实例，超时或被中断返回 {@code null}
     */
    RLock tryLock(String lockKey, long waitTime, long leaseTime, TimeUnit timeUnit);

    /**
     * 安全释放分布式锁（仅当锁实例非空且由当前线程持有时才执行解锁）
     *
     * @param lock 加锁方法返回的 {@link RLock} 实例，允许为 {@code null}
     * @return 成功释放返回 {@code true}，未持有或释放失败返回 {@code false}
     */
    boolean releaseLock(RLock lock);

    /**
     * 在分布式锁保护下执行带返回值的业务逻辑（默认启用看门狗自动续期，并在结束时自动释放锁）
     *
     * @param lockKey  锁的唯一键
     * @param waitTime 最大等待时间
     * @param timeUnit 时间单位
     * @param action   受保护的业务回调
     * @param <T>      业务返回值类型
     * @return 业务执行结果
     * @throws IllegalStateException 在等待时间内未能获取到锁时抛出
     */
    <T> T executeWithLock(String lockKey, long waitTime, TimeUnit timeUnit, Supplier<T> action);

    /**
     * 在分布式锁保护下执行带返回值的业务逻辑，支持指定锁租约时间并在结束时自动释放锁
     *
     * @param lockKey   锁的唯一键
     * @param waitTime  最大等待时间
     * @param leaseTime 锁持有超时时间（小于等于 0 表示启用看门狗自动续期）
     * @param timeUnit  时间单位
     * @param action    受保护的业务回调
     * @param <T>       业务返回值类型
     * @return 业务执行结果
     * @throws IllegalStateException 在等待时间内未能获取到锁时抛出
     */
    <T> T executeWithLock(
            String lockKey,
            long waitTime,
            long leaseTime,
            TimeUnit timeUnit,
            Supplier<T> action);

    /**
     * 尝试获取分布式锁并执行无返回值业务逻辑（默认启用看门狗自动续期）
     *
     * @param lockKey  锁的唯一键
     * @param waitTime 最大等待时间
     * @param timeUnit 时间单位
     * @param action   受保护的业务回调
     * @return 成功获取锁并执行完成返回 {@code true}，未获取到锁返回 {@code false}
     */
    boolean runWithLock(String lockKey, long waitTime, TimeUnit timeUnit, Runnable action);

    /**
     * 尝试获取分布式锁并执行无返回值业务逻辑，支持指定锁租约时间
     *
     * @param lockKey   锁的唯一键
     * @param waitTime  最大等待时间
     * @param leaseTime 锁持有超时时间（小于等于 0 表示启用看门狗自动续期）
     * @param timeUnit  时间单位
     * @param action    受保护的业务回调
     * @return 成功获取锁并执行完成返回 {@code true}，未获取到锁返回 {@code false}
     */
    boolean runWithLock(
            String lockKey,
            long waitTime,
            long leaseTime,
            TimeUnit timeUnit,
            Runnable action);
}
