package org.epsda.common.core.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jdk8.Jdk8Module;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalTimeSerializer;
import com.fasterxml.jackson.module.paramnames.ParameterNamesModule;
import org.epsda.common.domain.constants.CoreConstants;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Created with IntelliJ IDEA.
 * Description: 基于 Jackson 的 JSON 序列化与反序列化工具类
 * Author: EPSDA
 * Date: 2026/11/19
 * Time: 17:15
 * Package Name: org.epsda.common.core.utils
 * Project Name: epsda-java-base
 */
public final class JsonUtil {

    /**
     * 全局线程安全的 ObjectMapper 实例，禁止对外暴露可变引用
     */
    private static final ObjectMapper OBJECT_MAPPER;

    /**
     * 线程安全、不可变的格式化输出 Writer
     */
    private static final ObjectWriter PRETTY_WRITER;

    static {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(CoreConstants.DATE_TIME_PATTERN);
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern(CoreConstants.DATE_PATTERN);
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern(CoreConstants.TIME_PATTERN);

        // 必须在 JavaTimeModule 之后通过独立 SimpleModule 注册自定义时间格式，否则会被 JavaTimeModule.setupModule 覆盖
        SimpleModule customTimeModule = new SimpleModule("epsda-java-time-module")
                .addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(dateTimeFormatter))
                .addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(dateTimeFormatter))
                .addSerializer(LocalDate.class, new LocalDateSerializer(dateFormatter))
                .addDeserializer(LocalDate.class, new LocalDateDeserializer(dateFormatter))
                .addSerializer(LocalTime.class, new LocalTimeSerializer(timeFormatter))
                .addDeserializer(LocalTime.class, new LocalTimeDeserializer(timeFormatter));

        OBJECT_MAPPER = JsonMapper.builder()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
                .configure(DeserializationFeature.FAIL_ON_INVALID_SUBTYPE, false)
                .configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false)
                .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false)
                .configure(SerializationFeature.WRITE_DATE_KEYS_AS_TIMESTAMPS, false)
                .addModule(new Jdk8Module())
                .addModule(new ParameterNamesModule())
                .addModule(new JavaTimeModule())
                .addModule(customTimeModule)
                .defaultDateFormat(new SimpleDateFormat(CoreConstants.DATE_TIME_PATTERN))
                .defaultPropertyInclusion(JsonInclude.Value.construct(
                        JsonInclude.Include.NON_NULL,
                        JsonInclude.Include.NON_NULL
                ))
                .build();
        PRETTY_WRITER = OBJECT_MAPPER.writerWithDefaultPrettyPrinter();
    }

    private JsonUtil() {
    }

    /**
     * 创建与全局序列化规则一致的独立 {@link ObjectMapper} 副本
     * <p>供消息队列、缓存等基础设施组件复用统一日期格式与空值策略，避免直接暴露全局共享实例。</p>
     *
     * @return 独立的 {@link ObjectMapper} 副本
     */
    public static ObjectMapper copyObjectMapper() {
        return OBJECT_MAPPER.copy();
    }

    /**
     * 将对象序列化为紧凑的 JSON 字符串
     * <p>若对象为 {@code null} 则返回 {@code null}；若对象本身为 {@link String} 则直接返回原字符串，避免重复转义。</p>
     *
     * @param obj 待序列化对象
     * @param <T> 待序列化对象类型
     * @return JSON 字符串
     * @throws IllegalStateException 序列化失败时抛出
     */
    public static <T> String toJson(T obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof String str) {
            return str;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize object to JSON", e);
        }
    }

    /**
     * 将对象序列化为带缩进和换行的格式化 JSON 字符串
     * <p>若对象为 {@code null} 则返回 {@code null}；若对象本身为 {@link String} 则直接返回原字符串。</p>
     *
     * @param obj 待序列化对象
     * @param <T> 待序列化对象类型
     * @return 格式化后的 JSON 字符串
     * @throws IllegalStateException 序列化失败时抛出
     */
    public static <T> String toPrettyJson(T obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof String str) {
            return str;
        }
        try {
            return PRETTY_WRITER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize object to pretty JSON", e);
        }
    }

    /**
     * 将 JSON 字符串反序列化为指定非泛型对象
     * <p>若 {@code json} 为 {@code null} 或空白字符串则返回 {@code null}；若目标类型为 {@link String} 则直接返回原字符串。</p>
     *
     * @param json  JSON 字符串
     * @param clazz 目标类型
     * @param <T>   目标对象类型
     * @return 反序列化后的对象
     * @throws IllegalArgumentException 目标类型为 {@code null} 时抛出
     * @throws IllegalStateException    反序列化失败时抛出
     */
    public static <T> T fromJson(String json, Class<T> clazz) {
        if (clazz == null) {
            throw new IllegalArgumentException("Target class must not be null");
        }
        if (json == null || json.isBlank()) {
            return null;
        }
        if (clazz == String.class) {
            return clazz.cast(json);
        }
        try {
            return OBJECT_MAPPER.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to deserialize JSON to " + clazz.getName(), e);
        }
    }

    /**
     * 将 JSON 字符串反序列化为复杂或嵌套泛型对象（通过 {@link TypeReference} 保留编译期完整泛型信息，解决泛型擦除问题）
     * <p>适用于编译期已知具体泛型参数的场景，例如 {@code new TypeReference<ResultWrapper<List<User>>>() {}}。</p>
     *
     * @param json          JSON 字符串
     * @param typeReference 携带完整泛型信息的类型引用
     * @param <T>           目标对象类型
     * @return 反序列化后的对象
     * @throws IllegalArgumentException {@code typeReference} 为 {@code null} 时抛出
     * @throws IllegalStateException    反序列化失败时抛出
     */
    public static <T> T fromJson(String json, TypeReference<T> typeReference) {
        if (typeReference == null) {
            throw new IllegalArgumentException("TypeReference must not be null");
        }
        if (json == null || json.isBlank()) {
            return null;
        }
        if (String.class.equals(typeReference.getType())) {
            @SuppressWarnings("unchecked")
            T result = (T) json;
            return result;
        }
        try {
            return OBJECT_MAPPER.readValue(json, typeReference);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "Failed to deserialize JSON to " + typeReference.getType().getTypeName(), e);
        }
    }

    /**
     * 将 JSON 字符串反序列化为指定 {@link JavaType} 对应的对象
     *
     * @param json     JSON 字符串
     * @param javaType Jackson 类型描述对象
     * @param <T>      目标对象类型
     * @return 反序列化后的对象
     * @throws IllegalArgumentException {@code javaType} 为 {@code null} 时抛出
     * @throws IllegalStateException    反序列化失败时抛出
     */
    public static <T> T fromJson(String json, JavaType javaType) {
        if (javaType == null) {
            throw new IllegalArgumentException("JavaType must not be null");
        }
        if (json == null || json.isBlank()) {
            return null;
        }
        // 检查javaType本身是否是String类型，如果是直接返回String对象
        if (javaType.hasRawClass(String.class)) {
            // 压制编译器的泛型未检查转换警告
            @SuppressWarnings("unchecked")
            T result = (T) json;
            return result;
        }
        try {
            return OBJECT_MAPPER.readValue(json, javaType);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to deserialize JSON to " + javaType, e);
        }
    }

    /**
     * 将 JSON 字符串反序列化为参数化泛型对象（解决运行期动态传入泛型 {@link Class} 时的泛型擦除问题）
     * <p>适用于泛型方法内部无法通过 {@code new TypeReference<Wrapper<T>>() {}} 获取真实类型的场景，
     * 例如 {@code fromJson(json, ResultWrapper.class, User.class)}。</p>
     *
     * @param json             JSON 字符串
     * @param parametrized     外层泛型类
     * @param parameterClasses 泛型参数类型数组（按声明顺序传入）
     * @param <T>              目标对象类型
     * @return 反序列化后的对象
     * @throws IllegalArgumentException 外层类型或任一泛型参数类型为 {@code null}／空数组时抛出
     * @throws IllegalStateException    反序列化失败时抛出
     */
    public static <T> T fromJson(String json, Class<?> parametrized, Class<?>... parameterClasses) {
        if (parametrized == null) {
            throw new IllegalArgumentException("Parametrized class must not be null");
        }
        if (parameterClasses == null || parameterClasses.length == 0) {
            throw new IllegalArgumentException("Parameter classes must not be empty");
        }
        for (Class<?> parameterClass : parameterClasses) {
            if (parameterClass == null) {
                throw new IllegalArgumentException("Parameter class must not be null");
            }
        }
        if (json == null || json.isBlank()) {
            return null;
        }
        JavaType javaType = OBJECT_MAPPER.getTypeFactory()
                .constructParametricType(parametrized, parameterClasses);
        return fromJson(json, javaType);
    }

    /**
     * 将 JSON 数组字符串反序列化为强类型 {@link List}，避免泛型擦除导致元素退化为 {@link LinkedHashMap}
     *
     * @param json         JSON 数组字符串
     * @param elementClass 集合元素类型
     * @param <T>          元素类型
     * @return 元素类型为 {@code T} 的列表，{@code json} 为 {@code null} 或空白字符串时返回 {@code null}
     * @throws IllegalArgumentException {@code elementClass} 为 {@code null} 时抛出
     * @throws IllegalStateException    反序列化失败时抛出
     */
    public static <T> List<T> fromJsonToList(String json, Class<T> elementClass) {
        if (elementClass == null) {
            throw new IllegalArgumentException("Element class must not be null");
        }
        if (json == null || json.isBlank()) {
            return null;
        }
        JavaType javaType = OBJECT_MAPPER.getTypeFactory()
                .constructCollectionType(List.class, elementClass);
        return fromJson(json, javaType);
    }

    /**
     * 将 JSON 对象字符串反序列化为指定键值类型的有序 {@link Map}，避免泛型擦除导致值退化为 {@link LinkedHashMap}
     *
     * @param json       JSON 对象字符串
     * @param keyClass   键类型
     * @param valueClass 值类型
     * @param <K>        键类型
     * @param <V>        值类型
     * @return 有序 {@link Map}（底层实现为 {@link LinkedHashMap}），{@code json} 为 {@code null} 或空白字符串时返回 {@code null}
     * @throws IllegalArgumentException {@code keyClass} 或 {@code valueClass} 为 {@code null} 时抛出
     * @throws IllegalStateException    反序列化失败时抛出
     */
    public static <K, V> Map<K, V> fromJsonToMap(String json, Class<K> keyClass, Class<V> valueClass) {
        if (keyClass == null) {
            throw new IllegalArgumentException("Key class must not be null");
        }
        if (valueClass == null) {
            throw new IllegalArgumentException("Value class must not be null");
        }
        if (json == null || json.isBlank()) {
            return null;
        }
        JavaType javaType = OBJECT_MAPPER.getTypeFactory()
                .constructMapType(LinkedHashMap.class, keyClass, valueClass);
        return fromJson(json, javaType);
    }
}
