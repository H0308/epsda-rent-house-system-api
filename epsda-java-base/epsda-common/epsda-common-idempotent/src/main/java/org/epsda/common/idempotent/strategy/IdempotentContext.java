package org.epsda.common.idempotent.strategy;

import jakarta.servlet.http.HttpServletRequest;
import org.epsda.common.idempotent.annotation.Idempotent;

/**
 * Created with IntelliJ IDEA.
 * Description: 单次防重与幂等执行上下文
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 10:00
 * Package Name: org.epsda.common.idempotent.strategy
 * Project Name: epsda-java-base
 *
 * @param annotation 方法上的 {@link Idempotent} 注解
 * @param lockKey    计算得到的 Redis 防重 Key
 * @param intervalMs 生效的时间窗口（毫秒）
 * @param request    当前 HTTP 请求（可能为 {@code null}）
 */
public record IdempotentContext(
        Idempotent annotation,
        String lockKey,
        long intervalMs,
        HttpServletRequest request
) {
}
