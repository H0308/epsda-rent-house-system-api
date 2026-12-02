package org.epsda.common.idempotent.annotation;

import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.idempotent.enums.IdempotentMode;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

/**
 * Created with IntelliJ IDEA.
 * Description: 控制器接口防重复提交与幂等校验注解
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 10:00
 * Package Name: org.epsda.common.idempotent.annotation
 * Project Name: epsda-java-base
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {

    /**
     * 幂等策略模式，默认使用短时间窗防重复提交
     *
     * @return 幂等模式
     */
    IdempotentMode mode() default IdempotentMode.REPEAT_SUBMIT;

    /**
     * 可选 SpEL 业务键表达式（例如 {@code "#id"} 或 {@code "#request.dictCode"}），
     * 留空时自动基于请求入参计算 SHA-256 摘要
     *
     * @return SpEL 表达式
     */
    String key() default "";

    /**
     * 防重时间窗口长度；小于等于 0 时自动回退至 {@code epsda.idempotent.default-interval-ms}
     *
     * @return 窗口时长
     */
    long interval() default -1L;

    /**
     * 防重时间窗口单位
     *
     * @return 时间单位
     */
    TimeUnit timeUnit() default TimeUnit.MILLISECONDS;

    /**
     * 是否将当前操作人（已登录账号或客户端 IP）纳入防重 Key 维度
     *
     * @return {@code true} 按操作人隔离，{@code false} 全局共享互斥
     */
    boolean includeOperator() default true;

    /**
     * 业务方法抛出异常时是否立即释放占位 Key，默认释放以便用户修正参数后重试
     *
     * @return {@code true} 异常时释放
     */
    boolean delOnError() default true;

    /**
     * 业务方法正常返回后是否立即释放占位 Key；默认保留至窗口期满以防止手抖连点
     *
     * @return {@code true} 成功后立即释放
     */
    boolean delOnSuccess() default false;

    /**
     * 触发重复提交拦截时返回的业务错误码
     *
     * @return 错误码枚举
     */
    ResultCode resultCode() default ResultCode.TOO_MANY_REQUESTS;
}
