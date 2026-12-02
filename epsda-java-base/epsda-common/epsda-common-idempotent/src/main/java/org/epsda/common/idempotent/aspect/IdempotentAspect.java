package org.epsda.common.idempotent.aspect;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.epsda.common.idempotent.annotation.Idempotent;
import org.epsda.common.idempotent.config.IdempotentProperties;
import org.epsda.common.idempotent.constants.IdempotentConstants;
import org.epsda.common.idempotent.enums.IdempotentMode;
import org.epsda.common.idempotent.strategy.IdempotentContext;
import org.epsda.common.idempotent.strategy.IdempotentStrategy;
import org.epsda.common.idempotent.support.IdempotentActorResolver;
import org.epsda.common.idempotent.support.IdempotentKeyGenerator;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.annotation.Order;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Created with IntelliJ IDEA.
 * Description: 接口防重复提交与幂等环绕切面（位于操作日志切面内层执行，确保拦截记录可入审计日志）
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 10:00
 * Package Name: org.epsda.common.idempotent.aspect
 * Project Name: epsda-java-base
 */
@Aspect
@Order(IdempotentConstants.ASPECT_ORDER)
public class IdempotentAspect {

    private final Map<IdempotentMode, IdempotentStrategy> strategyMap;
    private final IdempotentKeyGenerator keyGenerator;
    private final IdempotentProperties properties;
    private final ObjectProvider<IdempotentActorResolver> actorResolverProvider;
    private final String serviceName;

    public IdempotentAspect(List<IdempotentStrategy> strategies,
                            IdempotentKeyGenerator keyGenerator,
                            IdempotentProperties properties,
                            ObjectProvider<IdempotentActorResolver> actorResolverProvider,
                            String serviceName) {
        this.strategyMap = new EnumMap<>(IdempotentMode.class);
        if (strategies != null) {
            for (IdempotentStrategy strategy : strategies) {
                this.strategyMap.put(strategy.mode(), strategy);
            }
        }
        this.keyGenerator = keyGenerator;
        this.properties = properties;
        this.actorResolverProvider = actorResolverProvider;
        this.serviceName = StringUtils.hasText(serviceName)
                ? serviceName.trim()
                : IdempotentConstants.UNKNOWN_SERVICE_NAME;
    }

    @Around("@annotation(idempotent)")
    public Object around(ProceedingJoinPoint joinPoint, Idempotent idempotent) throws Throwable {
        IdempotentStrategy strategy = strategyMap.get(idempotent.mode());
        if (strategy == null) {
            throw new UnsupportedOperationException("暂不支持的幂等模式：" + idempotent.mode());
        }

        HttpServletRequest request = currentHttpServletRequest();
        long intervalMs = resolveIntervalMs(idempotent);
        String lockKey = keyGenerator.generateKey(
                idempotent,
                joinPoint,
                request,
                serviceName,
                properties,
                actorResolverProvider
        );

        IdempotentContext context = new IdempotentContext(idempotent, lockKey, intervalMs, request);
        return strategy.execute(context, joinPoint);
    }

    private long resolveIntervalMs(Idempotent idempotent) {
        if (idempotent.interval() > 0) {
            long millis = idempotent.timeUnit().toMillis(idempotent.interval());
            if (millis > 0) {
                return millis;
            }
        }
        return properties.resolveDefaultIntervalMs();
    }

    private HttpServletRequest currentHttpServletRequest() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletAttributes) {
            return servletAttributes.getRequest();
        }
        return null;
    }
}
