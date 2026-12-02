package org.epsda.common.operlog.support;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.aspectj.lang.reflect.MethodSignature;
import org.epsda.common.core.utils.JsonUtil;
import org.epsda.common.operlog.constants.OperLogConstants;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Errors;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.security.Principal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Created with IntelliJ IDEA.
 * Description: 操作日志入参、响应与异常文本的脱敏序列化及安全截断工具
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:05
 * Package Name: org.epsda.common.operlog.support
 * Project Name: epsda-java-base
 */
public class OperLogSanitizer {

    private static final String ARG_PREFIX = "arg";
    private static final String FILE_NAME_KEY = "fileName";
    private static final String CONTENT_TYPE_KEY = "contentType";
    private static final String FILE_SIZE_KEY = "size";
    private static final String UNSERIALIZABLE_FALLBACK = "[unserializable]";

    private final ObjectMapper objectMapper;
    private final Set<String> normalizedSensitiveFields;

    public OperLogSanitizer(Collection<String> sensitiveFields) {
        this.objectMapper = JsonUtil.copyObjectMapper();
        this.normalizedSensitiveFields = new HashSet<>();
        if (sensitiveFields != null) {
            for (String field : sensitiveFields) {
                if (StringUtils.hasText(field)) {
                    this.normalizedSensitiveFields.add(normalizeKey(field));
                }
            }
        }
    }

    /**
     * 将方法入参过滤、脱敏并序列化为截断后的 JSON 字符串
     *
     * @param signature 切点方法签名
     * @param args      实参数组
     * @param maxLength 最大保留长度
     * @return 处理后的入参 JSON 字符串
     */
    public String sanitizeArgs(MethodSignature signature, Object[] args, int maxLength) {
        if (args == null || args.length == 0) {
            return OperLogConstants.EMPTY_STRING;
        }
        String[] paramNames = signature == null ? null : signature.getParameterNames();
        Map<String, Object> argMap = new LinkedHashMap<>();
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (isIgnoredArgument(arg)) {
                continue;
            }
            String paramName = (paramNames != null && i < paramNames.length && StringUtils.hasText(paramNames[i]))
                    ? paramNames[i]
                    : ARG_PREFIX + i;
            if (isSensitiveKey(paramName)) {
                argMap.put(paramName, OperLogConstants.SENSITIVE_MASK);
            } else {
                argMap.put(paramName, convertSpecialArg(arg));
            }
        }
        if (argMap.isEmpty()) {
            return OperLogConstants.EMPTY_STRING;
        }
        return sanitizeObject(argMap, maxLength);
    }

    /**
     * 将任意对象脱敏并序列化为截断后的 JSON 字符串
     *
     * @param value     目标对象
     * @param maxLength 最大保留长度
     * @return 处理后的 JSON 字符串
     */
    public String sanitizeObject(Object value, int maxLength) {
        if (value == null) {
            return OperLogConstants.EMPTY_STRING;
        }
        try {
            JsonNode root = objectMapper.valueToTree(value);
            maskNode(root);
            String json = objectMapper.writeValueAsString(root);
            return truncate(json, maxLength);
        } catch (Exception ex) {
            return truncate(UNSERIALIZABLE_FALLBACK, maxLength);
        }
    }

    /**
     * 安全截断普通文本（不抛出异常）
     *
     * @param text      原始文本
     * @param maxLength 最大字符数
     * @return 截断后的文本
     */
    public String truncate(String text, int maxLength) {
        if (!StringUtils.hasText(text)) {
            return OperLogConstants.EMPTY_STRING;
        }
        if (maxLength <= 0 || text.length() <= maxLength) {
            return text;
        }
        int suffixLen = OperLogConstants.TRUNCATE_SUFFIX.length();
        if (maxLength <= suffixLen) {
            return text.substring(0, maxLength);
        }
        return text.substring(0, maxLength - suffixLen) + OperLogConstants.TRUNCATE_SUFFIX;
    }

    private void maskNode(JsonNode node) {
        if (node == null) {
            return;
        }
        if (node instanceof ObjectNode objectNode) {
            List<String> fieldNames = new ArrayList<>();
            Iterator<String> iterator = objectNode.fieldNames();
            while (iterator.hasNext()) {
                fieldNames.add(iterator.next());
            }
            for (String fieldName : fieldNames) {
                if (isSensitiveKey(fieldName)) {
                    objectNode.put(fieldName, OperLogConstants.SENSITIVE_MASK);
                } else {
                    maskNode(objectNode.get(fieldName));
                }
            }
        } else if (node instanceof ArrayNode arrayNode) {
            for (JsonNode item : arrayNode) {
                maskNode(item);
            }
        }
    }

    private Object convertSpecialArg(Object arg) {
        if (arg instanceof MultipartFile file) {
            return describeFile(file);
        }
        if (arg instanceof MultipartFile[] files) {
            List<Map<String, Object>> list = new ArrayList<>(files.length);
            for (MultipartFile file : files) {
                list.add(describeFile(file));
            }
            return list;
        }
        if (arg instanceof Collection<?> collection && !collection.isEmpty()) {
            boolean containsMultipart = collection.stream().anyMatch(MultipartFile.class::isInstance);
            if (containsMultipart) {
                List<Object> list = new ArrayList<>(collection.size());
                for (Object item : collection) {
                    list.add(item instanceof MultipartFile file ? describeFile(file) : item);
                }
                return list;
            }
        }
        return arg;
    }

    private Map<String, Object> describeFile(MultipartFile file) {
        Map<String, Object> meta = new LinkedHashMap<>();
        if (file == null) {
            return meta;
        }
        meta.put(FILE_NAME_KEY, file.getOriginalFilename());
        meta.put(CONTENT_TYPE_KEY, file.getContentType());
        meta.put(FILE_SIZE_KEY, file.getSize());
        return meta;
    }

    private boolean isIgnoredArgument(Object arg) {
        return arg instanceof ServletRequest
                || arg instanceof ServletResponse
                || arg instanceof InputStream
                || arg instanceof OutputStream
                || arg instanceof Reader
                || arg instanceof Writer
                || arg instanceof BindingResult
                || arg instanceof Errors
                || arg instanceof Model
                || arg instanceof ModelMap
                || arg instanceof Principal
                || arg instanceof SessionStatus;
    }

    private boolean isSensitiveKey(String key) {
        return StringUtils.hasText(key) && normalizedSensitiveFields.contains(normalizeKey(key));
    }

    private String normalizeKey(String key) {
        return key.replace("_", "").replace("-", "").toLowerCase(Locale.ROOT);
    }
}
