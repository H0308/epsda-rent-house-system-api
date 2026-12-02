package org.epsda.common.idempotent.strategy;

import org.aspectj.lang.ProceedingJoinPoint;
import org.epsda.common.idempotent.enums.IdempotentMode;

/**
 * Created with IntelliJ IDEA.
 * Description: 防重复提交与幂等策略执行契约
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 10:00
 * Package Name: org.epsda.common.idempotent.strategy
 * Project Name: epsda-java-base
 */
public interface IdempotentStrategy {

    /**
     * 当前策略支持的幂等模式
     *
     * @return 幂等模式枚举
     */
    IdempotentMode mode();

    /**
     * 执行防重或幂等校验并代理调用目标方法
     *
     * @param context   防重上下文
     * @param joinPoint AOP 切点
     * @return 目标方法返回值
     * @throws Throwable 业务异常或防重拦截异常
     */
    Object execute(IdempotentContext context, ProceedingJoinPoint joinPoint) throws Throwable;
}
