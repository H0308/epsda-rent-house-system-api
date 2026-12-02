package org.epsda.common.idempotent.strategy;

import org.aspectj.lang.ProceedingJoinPoint;
import org.epsda.common.bizexception.exception.IdempotentException;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.idempotent.config.IdempotentProperties;
import org.epsda.common.idempotent.enums.IdempotentMode;
import org.epsda.common.redis.service.RedisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Created with IntelliJ IDEA.
 * Description: 基于 Redis SET NX PX 与原子比较删除的短时间窗防重复提交策略实现
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 10:00
 * Package Name: org.epsda.common.idempotent.strategy
 * Project Name: epsda-java-base
 */
public class RepeatSubmitStrategy implements IdempotentStrategy {

    private static final Logger LOGGER = LoggerFactory.getLogger(RepeatSubmitStrategy.class);

    private final ObjectProvider<RedisService> redisServiceProvider;
    private final IdempotentProperties properties;

    public RepeatSubmitStrategy(ObjectProvider<RedisService> redisServiceProvider,
                                IdempotentProperties properties) {
        this.redisServiceProvider = redisServiceProvider;
        this.properties = properties;
    }

    @Override
    public IdempotentMode mode() {
        return IdempotentMode.REPEAT_SUBMIT;
    }

    @Override
    public Object execute(IdempotentContext context, ProceedingJoinPoint joinPoint) throws Throwable {
        RedisService redisService = redisServiceProvider.getIfAvailable();
        if (redisService == null) {
            if (properties.isFailOpen()) {
                LOGGER.warn("未检测到 RedisService Bean，已降级放行接口防重校验，lockKey={}", context.lockKey());
                return joinPoint.proceed();
            }
            throw new IllegalStateException("未检测到 RedisService Bean，无法执行接口防重校验");
        }

        String token = UUID.randomUUID().toString();
        boolean acquired;
        try {
            acquired = redisService.setCacheObjectIfAbsent(
                    context.lockKey(),
                    token,
                    context.intervalMs(),
                    TimeUnit.MILLISECONDS
            );
        } catch (Exception ex) {
            if (properties.isFailOpen()) {
                LOGGER.error("Redis 防重占坑异常，已按 fail-open 降级放行，lockKey={}", context.lockKey(), ex);
                return joinPoint.proceed();
            }
            throw ex;
        }

        if (!acquired) {
            ResultCode errorCode = context.annotation().resultCode();
            if (errorCode == null || errorCode == ResultCode.SUCCESS) {
                errorCode = ResultCode.TOO_MANY_REQUESTS;
            }
            throw new IdempotentException(errorCode);
        }

        try {
            Object result = joinPoint.proceed();
            if (context.annotation().delOnSuccess()) {
                releaseSafely(redisService, context.lockKey(), token);
            }
            return result;
        } catch (Throwable ex) {
            if (context.annotation().delOnError()) {
                releaseSafely(redisService, context.lockKey(), token);
            }
            throw ex;
        }
    }

    private void releaseSafely(RedisService redisService, String lockKey, String token) {
        try {
            redisService.compareAndDelete(lockKey, token);
        } catch (Exception ex) {
            LOGGER.warn("释放防重占位 Key 异常，已忽略，lockKey={}，原因={}", lockKey, ex.getMessage());
        }
    }
}
