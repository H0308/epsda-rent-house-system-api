package org.epsda.common.redis.service.impl;

import org.epsda.common.redis.service.RedissonLockService;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.Assert;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Created with IntelliJ IDEA.
 * Description: 基于 Redisson 的分布式锁服务实现类
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 16:50
 * Package Name: org.epsda.common.redis.service.impl
 * Project Name: epsda-java-base
 */
public class RedissonLockServiceImpl implements RedissonLockService {

    private static final Logger log = LoggerFactory.getLogger(RedissonLockServiceImpl.class);

    /**
     * Redisson 启用看门狗自动续期的租约时长标识
     */
    private static final long WATCHDOG_LEASE_TIME = -1L;

    private final RedissonClient redissonClient;

    /**
     * 构造 Redisson 分布式锁服务实现
     *
     * @param redissonClient Redisson 客户端
     */
    public RedissonLockServiceImpl(RedissonClient redissonClient) {
        Assert.notNull(redissonClient, "RedissonClient must not be null");
        this.redissonClient = redissonClient;
    }

    @Override
    public RedissonClient getRedissonClient() {
        return redissonClient;
    }

    @Override
    public RLock acquire(String lockKey) {
        return acquire(lockKey, WATCHDOG_LEASE_TIME, TimeUnit.MILLISECONDS);
    }

    @Override
    public RLock acquire(String lockKey, long leaseTime, TimeUnit timeUnit) {
        Assert.hasText(lockKey, "Lock key must not be blank");
        Assert.notNull(timeUnit, "TimeUnit must not be null");
        RLock lock = redissonClient.getLock(lockKey);
        if (leaseTime <= 0L) {
            lock.lock();
        } else {
            lock.lock(leaseTime, timeUnit);
        }
        return lock;
    }

    @Override
    public RLock tryLock(String lockKey, long waitTime, TimeUnit timeUnit) {
        return tryLock(lockKey, waitTime, WATCHDOG_LEASE_TIME, timeUnit);
    }

    @Override
    public RLock tryLock(String lockKey, long waitTime, long leaseTime, TimeUnit timeUnit) {
        Assert.hasText(lockKey, "Lock key must not be blank");
        Assert.notNull(timeUnit, "TimeUnit must not be null");
        RLock lock = redissonClient.getLock(lockKey);
        try {
            long resolvedLeaseTime = leaseTime <= 0L ? WATCHDOG_LEASE_TIME : leaseTime;
            boolean acquired = lock.tryLock(waitTime, resolvedLeaseTime, timeUnit);
            return acquired ? lock : null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("Thread interrupted while acquiring distributed lock, lockKey={}", lockKey, e);
            return null;
        }
    }

    @Override
    public boolean releaseLock(RLock lock) {
        if (lock == null) {
            return false;
        }
        if (!lock.isHeldByCurrentThread()) {
            return false;
        }
        try {
            lock.unlock();
            return true;
        } catch (RuntimeException e) {
            log.error("Failed to release distributed lock, lockName={}", lock.getName(), e);
            return false;
        }
    }

    @Override
    public <T> T executeWithLock(String lockKey, long waitTime, TimeUnit timeUnit, Supplier<T> action) {
        return executeWithLock(lockKey, waitTime, WATCHDOG_LEASE_TIME, timeUnit, action);
    }

    @Override
    public <T> T executeWithLock(
            String lockKey,
            long waitTime,
            long leaseTime,
            TimeUnit timeUnit,
            Supplier<T> action) {
        Assert.notNull(action, "Lock action must not be null");
        RLock lock = tryLock(lockKey, waitTime, leaseTime, timeUnit);
        if (lock == null) {
            throw new IllegalStateException("Failed to acquire distributed lock for key: " + lockKey);
        }
        try {
            return action.get();
        } finally {
            releaseLock(lock);
        }
    }

    @Override
    public boolean runWithLock(String lockKey, long waitTime, TimeUnit timeUnit, Runnable action) {
        return runWithLock(lockKey, waitTime, WATCHDOG_LEASE_TIME, timeUnit, action);
    }

    @Override
    public boolean runWithLock(
            String lockKey,
            long waitTime,
            long leaseTime,
            TimeUnit timeUnit,
            Runnable action) {
        Assert.notNull(action, "Lock action must not be null");
        RLock lock = tryLock(lockKey, waitTime, leaseTime, timeUnit);
        if (lock == null) {
            return false;
        }
        try {
            action.run();
            return true;
        } finally {
            releaseLock(lock);
        }
    }
}
