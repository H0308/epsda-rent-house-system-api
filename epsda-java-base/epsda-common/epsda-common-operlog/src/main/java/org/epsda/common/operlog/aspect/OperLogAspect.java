package org.epsda.common.operlog.aspect;

import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.epsda.common.bizexception.exception.BusinessException;
import org.epsda.common.domain.constants.GatewayConstants;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.operlog.annotation.OperLog;
import org.epsda.common.operlog.config.OperLogProperties;
import org.epsda.common.operlog.constants.OperLogConstants;
import org.epsda.common.operlog.model.OperLogEvent;
import org.epsda.common.operlog.publisher.OperLogPublisher;
import org.epsda.common.operlog.support.ClientIpResolver;
import org.epsda.common.operlog.support.OperLogSanitizer;
import org.epsda.common.operlog.support.OperatorContextResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.annotation.Order;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Created with IntelliJ IDEA.
 * Description: 操作日志环绕切面，在主线程安全采样上下文与脱敏报文后异步发布日志事件
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:06
 * Package Name: org.epsda.common.operlog.aspect
 * Project Name: epsda-java-base
 */
@Aspect
@Order(OperLogConstants.ASPECT_ORDER)
public class OperLogAspect {

    private static final Logger LOGGER = LoggerFactory.getLogger(OperLogAspect.class);

    private final ObjectProvider<OperLogPublisher> operLogPublisherProvider;
    private final OperLogSanitizer sanitizer;
    private final OperLogProperties properties;
    private final ObjectProvider<OperatorContextResolver> operatorContextResolverProvider;
    private final String serviceName;

    public OperLogAspect(ObjectProvider<OperLogPublisher> operLogPublisherProvider,
                         OperLogSanitizer sanitizer,
                         OperLogProperties properties,
                         ObjectProvider<OperatorContextResolver> operatorContextResolverProvider,
                         String serviceName) {
        this.operLogPublisherProvider = operLogPublisherProvider;
        this.sanitizer = sanitizer;
        this.properties = properties;
        this.operatorContextResolverProvider = operatorContextResolverProvider;
        this.serviceName = StringUtils.hasText(serviceName)
                ? serviceName.trim()
                : OperLogConstants.UNKNOWN_SERVICE_NAME;
    }

    @Around("@annotation(operLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperLog operLog) throws Throwable {
        long startNanos = System.nanoTime();
        LocalDateTime operateTime = LocalDateTime.now();
        String eventId = UUID.randomUUID().toString();

        HttpServletRequest request = currentHttpServletRequest();
        String requestMethod = request == null ? OperLogConstants.EMPTY_STRING : safeText(request.getMethod());
        String requestUri = request == null
                ? OperLogConstants.EMPTY_STRING
                : sanitizer.truncate(request.getRequestURI(), OperLogConstants.MAX_PATH_OR_METHOD_LENGTH);
        String clientIp = ClientIpResolver.resolve(request);
        String userAgent = request == null
                ? OperLogConstants.EMPTY_STRING
                : sanitizer.truncate(request.getHeader(OperLogConstants.HEADER_USER_AGENT),
                        OperLogConstants.MAX_USER_AGENT_LENGTH);
        String traceId = resolveTraceId(request);

        MethodSignature signature = joinPoint.getSignature() instanceof MethodSignature ms ? ms : null;
        String methodName = sanitizer.truncate(resolveMethodName(joinPoint), OperLogConstants.MAX_PATH_OR_METHOD_LENGTH);
        String title = resolveTitle(operLog, signature);

        // 执行前采样操作人（覆盖退出登录等执行后清除会话的场景）与请求入参
        OperatorContextResolver.OperatorContext operator = resolveOperatorSafely();
        String requestParams = operLog.saveRequest()
                ? sanitizer.sanitizeArgs(signature, joinPoint.getArgs(), properties.getMaxParamLength())
                : OperLogConstants.EMPTY_STRING;

        Object result = null;
        Throwable thrown = null;
        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable ex) {
            thrown = ex;
            throw ex;
        } finally {
            publishSafely(eventId, traceId, operLog, title, operator, requestMethod, requestUri, methodName,
                    clientIp, userAgent, requestParams, result, thrown, startNanos, operateTime);
        }
    }

    private void publishSafely(String eventId,
                               String traceId,
                               OperLog operLog,
                               String title,
                               OperatorContextResolver.OperatorContext preOperator,
                               String requestMethod,
                               String requestUri,
                               String methodName,
                               String clientIp,
                               String userAgent,
                               String requestParams,
                               Object result,
                               Throwable thrown,
                               long startNanos,
                               LocalDateTime operateTime) {
        try {
            // 执行前未登录时在执行后补采一次，覆盖登录接口成功建立会话的场景
            OperatorContextResolver.OperatorContext operator = preOperator != null
                    ? preOperator
                    : resolveOperatorSafely();

            OperLogEvent event = new OperLogEvent();
            event.setEventId(eventId);
            event.setTraceId(traceId);
            event.setServiceName(serviceName);
            event.setModule(operLog.module());
            event.setTitle(title);
            event.setOperType(operLog.type().getCode());

            if (operator != null) {
                event.setOperatorType(safeText(operator.accountType(), OperLogConstants.OPERATOR_TYPE_ANONYMOUS));
                event.setOperatorId(operator.accountId());
                event.setOperatorAccount(safeText(operator.account()));
                event.setOperatorName(safeText(operator.name()));
            } else {
                event.setOperatorType(OperLogConstants.OPERATOR_TYPE_ANONYMOUS);
                event.setOperatorAccount(OperLogConstants.EMPTY_STRING);
                event.setOperatorName(OperLogConstants.EMPTY_STRING);
            }

            event.setRequestMethod(requestMethod);
            event.setRequestUri(requestUri);
            event.setMethodName(methodName);
            event.setClientIp(clientIp);
            event.setUserAgent(userAgent);
            event.setRequestParams(requestParams);

            if (thrown == null) {
                event.setStatus(OperLogConstants.STATUS_SUCCESS);
                event.setErrorCode(OperLogConstants.EMPTY_STRING);
                event.setErrorMessage(OperLogConstants.EMPTY_STRING);
                event.setResponseResult(operLog.saveResponse()
                        ? sanitizer.sanitizeObject(result, properties.getMaxResultLength())
                        : OperLogConstants.EMPTY_STRING);
            } else {
                event.setStatus(OperLogConstants.STATUS_FAIL);
                event.setResponseResult(OperLogConstants.EMPTY_STRING);
                if (thrown instanceof BusinessException bizEx && bizEx.getResultCode() != null) {
                    event.setErrorCode(bizEx.getResultCode().getCode());
                    event.setErrorMessage(sanitizer.truncate(bizEx.getMessage(), properties.getMaxErrorLength()));
                } else {
                    event.setErrorCode(ResultCode.SYSTEM_ERROR.getCode());
                    String summary = thrown.getClass().getSimpleName()
                            + (StringUtils.hasText(thrown.getMessage()) ? ": " + thrown.getMessage() : "");
                    event.setErrorMessage(sanitizer.truncate(summary, properties.getMaxErrorLength()));
                }
            }

            event.setCostMs(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos));
            event.setOperateTime(operateTime);
            OperLogPublisher publisher = operLogPublisherProvider.getIfAvailable();
            if (publisher == null) {
                LOGGER.warn("未检测到可用的 OperLogPublisher Bean，已跳过操作日志上报，eventId={}", eventId);
                return;
            }
            publisher.publish(event);
        } catch (Exception ex) {
            LOGGER.warn("构建或发布操作日志事件异常，已忽略，eventId={}，原因={}", eventId, ex.getMessage());
        }
    }

    private OperatorContextResolver.OperatorContext resolveOperatorSafely() {
        OperatorContextResolver resolver = operatorContextResolverProvider.getIfAvailable();
        if (resolver == null) {
            return null;
        }
        try {
            return resolver.resolveCurrentOperator();
        } catch (Exception ex) {
            LOGGER.debug("解析操作人上下文失败，已降级为空上下文：{}", ex.getMessage());
            return null;
        }
    }

    private HttpServletRequest currentHttpServletRequest() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletAttributes) {
            return servletAttributes.getRequest();
        }
        return null;
    }

    private String resolveTraceId(HttpServletRequest request) {
        if (request == null) {
            return OperLogConstants.EMPTY_STRING;
        }
        String traceId = request.getHeader(OperLogConstants.HEADER_TRACE_ID);
        if (StringUtils.hasText(traceId)) {
            return traceId.trim();
        }
        String gatewayNonce = request.getHeader(GatewayConstants.HEADER_NONCE);
        return StringUtils.hasText(gatewayNonce) ? gatewayNonce.trim() : OperLogConstants.EMPTY_STRING;
    }

    private String resolveMethodName(ProceedingJoinPoint joinPoint) {
        return joinPoint.getSignature().getDeclaringTypeName() + "." + joinPoint.getSignature().getName();
    }

    private String resolveTitle(OperLog operLog, MethodSignature signature) {
        if (StringUtils.hasText(operLog.title())) {
            return operLog.title().trim();
        }
        if (signature != null) {
            String swaggerSummary = resolveSwaggerOperationSummary(signature.getMethod());
            if (StringUtils.hasText(swaggerSummary)) {
                return swaggerSummary.trim();
            }
            return signature.getName();
        }
        return operLog.module();
    }

    private String resolveSwaggerOperationSummary(Method method) {
        if (method == null) {
            return null;
        }
        for (Annotation annotation : method.getAnnotations()) {
            if (OperLogConstants.SWAGGER_OPERATION_ANNOTATION.equals(annotation.annotationType().getName())) {
                try {
                    Object summary = annotation.annotationType()
                            .getMethod(OperLogConstants.SWAGGER_OPERATION_SUMMARY_METHOD)
                            .invoke(annotation);
                    return summary instanceof String text ? text : null;
                } catch (Exception ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    private String safeText(String text) {
        return safeText(text, OperLogConstants.EMPTY_STRING);
    }

    private String safeText(String text, String fallback) {
        return StringUtils.hasText(text) ? text : fallback;
    }
}
