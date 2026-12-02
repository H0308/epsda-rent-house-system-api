package org.epsda.common.idempotent.support;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.epsda.common.core.utils.JsonUtil;
import org.epsda.common.idempotent.annotation.Idempotent;
import org.epsda.common.idempotent.config.IdempotentProperties;
import org.epsda.common.idempotent.constants.IdempotentConstants;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Errors;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.HandlerMapping;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Created with IntelliJ IDEA.
 * Description: 防重复提交 Redis Key 生成器（支持 SpEL 表达式与全量入参 SHA-256 摘要）
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 10:00
 * Package Name: org.epsda.common.idempotent.support
 * Project Name: epsda-java-base
 */
public class IdempotentKeyGenerator {

    private static final String FILE_NAME_KEY = "name";
    private static final String FILE_ORIGINAL_NAME_KEY = "originalFilename";
    private static final String FILE_SIZE_KEY = "size";
    private static final String FILE_CONTENT_TYPE_KEY = "contentType";
    private static final String SPEL_REQUEST_VAR = "request";

    private final ObjectMapper objectMapper;
    private final ExpressionParser expressionParser = new SpelExpressionParser();
    private final ParameterNameDiscoverer parameterNameDiscoverer = new DefaultParameterNameDiscoverer();
    private final Map<String, Expression> expressionCache = new ConcurrentHashMap<>();

    public IdempotentKeyGenerator() {
        this.objectMapper = JsonUtil.copyObjectMapper()
                .configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, true);
    }

    /**
     * 生成结构化的 Redis 防重键：{@code prefix + serviceName + ":" + actor + ":" + sha256(route + "|" + payload)}
     *
     * @param annotation            注解实例
     * @param joinPoint             切点对象
     * @param request               当前 HTTP 请求
     * @param serviceName           所属微服务名
     * @param properties            防重配置属性
     * @param actorResolverProvider 操作人解析器提供者
     * @return 完整的 Redis Key
     */
    public String generateKey(Idempotent annotation,
                              ProceedingJoinPoint joinPoint,
                              HttpServletRequest request,
                              String serviceName,
                              IdempotentProperties properties,
                              ObjectProvider<IdempotentActorResolver> actorResolverProvider) {
        String actor = resolveActor(annotation, request, actorResolverProvider);
        String route = resolveRoute(joinPoint, request);
        String payload = resolvePayload(annotation, joinPoint, request);
        String digest = sha256Hex(route + IdempotentConstants.ROUTE_PAYLOAD_SEPARATOR + payload);
        String resolvedService = StringUtils.hasText(serviceName)
                ? serviceName.trim()
                : IdempotentConstants.UNKNOWN_SERVICE_NAME;

        return properties.resolveKeyPrefix()
                + resolvedService
                + IdempotentConstants.KEY_SEPARATOR
                + actor
                + IdempotentConstants.KEY_SEPARATOR
                + digest;
    }

    private String resolveActor(Idempotent annotation,
                                HttpServletRequest request,
                                ObjectProvider<IdempotentActorResolver> actorResolverProvider) {
        if (!annotation.includeOperator()) {
            return IdempotentConstants.ACTOR_GLOBAL;
        }
        IdempotentActorResolver resolver = actorResolverProvider.getIfAvailable();
        if (resolver != null) {
            try {
                String actor = resolver.resolveActor(request);
                if (StringUtils.hasText(actor)) {
                    return actor.trim();
                }
            } catch (Exception ignored) {
                // 解析已登录操作人失败时安全回退为客户端 IP 维度
            }
        }
        String clientIp = IdempotentClientIpResolver.resolve(request);
        if (StringUtils.hasText(clientIp)) {
            return IdempotentConstants.ACTOR_IP_PREFIX + clientIp;
        }
        return IdempotentConstants.ACTOR_ANONYMOUS;
    }

    private String resolveRoute(ProceedingJoinPoint joinPoint, HttpServletRequest request) {
        if (request != null) {
            String httpMethod = StringUtils.hasText(request.getMethod())
                    ? request.getMethod().trim()
                    : IdempotentConstants.EMPTY_STRING;
            Object bestPattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
            String pattern = bestPattern instanceof String text && StringUtils.hasText(text)
                    ? text.trim()
                    : request.getRequestURI();
            return httpMethod + IdempotentConstants.KEY_SEPARATOR + pattern;
        }
        return joinPoint.getSignature().getDeclaringTypeName() + "#" + joinPoint.getSignature().getName();
    }

    private String resolvePayload(Idempotent annotation,
                                  ProceedingJoinPoint joinPoint,
                                  HttpServletRequest request) {
        if (StringUtils.hasText(annotation.key())) {
            return evaluateSpelKey(annotation.key().trim(), joinPoint, request);
        }
        return serializeArgs(joinPoint.getArgs());
    }

    private String evaluateSpelKey(String spel, ProceedingJoinPoint joinPoint, HttpServletRequest request) {
        Method method = joinPoint.getSignature() instanceof MethodSignature ms ? ms.getMethod() : null;
        EvaluationContext context = buildEvaluationContext(method, joinPoint.getArgs(), request);
        Expression expression = expressionCache.computeIfAbsent(spel, expressionParser::parseExpression);
        Object value = expression.getValue(context);
        if (value == null) {
            return IdempotentConstants.EMPTY_DIGEST_PLACEHOLDER;
        }
        return serializeSingleValue(value);
    }

    private EvaluationContext buildEvaluationContext(Method method, Object[] args, HttpServletRequest request) {
        StandardEvaluationContext context = new StandardEvaluationContext();
        if (request != null) {
            context.setVariable(SPEL_REQUEST_VAR, request);
        }
        if (method != null && args != null && args.length > 0) {
            String[] paramNames = parameterNameDiscoverer.getParameterNames(method);
            if (paramNames != null) {
                int bound = Math.min(paramNames.length, args.length);
                for (int i = 0; i < bound; i++) {
                    if (StringUtils.hasText(paramNames[i])) {
                        context.setVariable(paramNames[i], args[i]);
                    }
                }
            }
        }
        return context;
    }

    private String serializeArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return IdempotentConstants.EMPTY_DIGEST_PLACEHOLDER;
        }
        List<Object> normalizedArgs = new ArrayList<>(args.length);
        for (Object arg : args) {
            if (isIgnoredFrameworkArg(arg)) {
                continue;
            }
            normalizedArgs.add(normalizeArg(arg));
        }
        if (normalizedArgs.isEmpty()) {
            return IdempotentConstants.EMPTY_DIGEST_PLACEHOLDER;
        }
        return serializeSingleValue(normalizedArgs);
    }

    private boolean isIgnoredFrameworkArg(Object arg) {
        return arg instanceof ServletRequest
                || arg instanceof ServletResponse
                || arg instanceof HttpSession
                || arg instanceof BindingResult
                || arg instanceof Errors
                || arg instanceof Model
                || arg instanceof ModelMap
                || arg instanceof InputStream
                || arg instanceof OutputStream
                || arg instanceof Reader
                || arg instanceof Writer
                || arg instanceof Principal;
    }

    private Object normalizeArg(Object arg) {
        if (arg == null) {
            return null;
        }
        if (arg instanceof MultipartFile file) {
            return extractFileMetadata(file);
        }
        if (arg instanceof MultipartFile[] files) {
            List<Map<String, Object>> metadataList = new ArrayList<>(files.length);
            for (MultipartFile file : files) {
                metadataList.add(file == null ? null : extractFileMetadata(file));
            }
            return metadataList;
        }
        if (arg instanceof Collection<?> collection) {
            boolean containsMultipart = collection.stream().anyMatch(MultipartFile.class::isInstance);
            if (containsMultipart) {
                List<Object> normalized = new ArrayList<>(collection.size());
                for (Object item : collection) {
                    normalized.add(item instanceof MultipartFile file ? extractFileMetadata(file) : item);
                }
                return normalized;
            }
        }
        return arg;
    }

    private Map<String, Object> extractFileMetadata(MultipartFile file) {
        Map<String, Object> metadata = new LinkedHashMap<>(4);
        metadata.put(FILE_NAME_KEY, file.getName());
        metadata.put(FILE_ORIGINAL_NAME_KEY, file.getOriginalFilename());
        metadata.put(FILE_SIZE_KEY, file.getSize());
        metadata.put(FILE_CONTENT_TYPE_KEY, file.getContentType());
        return metadata;
    }

    private String serializeSingleValue(Object value) {
        if (value instanceof String str) {
            return str;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            return String.valueOf(value);
        }
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance(IdempotentConstants.HASH_ALGORITHM_SHA256);
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("不支持 SHA-256 摘要算法", ex);
        }
    }
}
