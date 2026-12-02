package org.epsda.common.core.utils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.type.TypeFactory;
import org.epsda.common.core.domain.SampleResult;
import org.epsda.common.core.domain.SampleUser;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Created with IntelliJ IDEA.
 * Description: JsonUtil 单元测试
 * Author: EPSDA
 * Date: 2026/11/19
 * Time: 17:58
 * Package Name: org.epsda.common.core.utils
 * Project Name: epsda-java-base
 */
class JsonUtilTest {

    private static final LocalDateTime FIXED_DATE_TIME = LocalDateTime.of(2026, 11, 19, 17, 30, 45);

    private static final LocalDate FIXED_DATE = LocalDate.of(2026, 11, 19);

    private static final LocalTime FIXED_TIME = LocalTime.of(17, 30, 45);

    private static final Date FIXED_LEGACY_DATE = Date.from(
            FIXED_DATE_TIME.atZone(ZoneId.systemDefault()).toInstant());

    @Test
    void testToJson() {
        SampleUser user = buildSampleUser(1L, "Alice");
        String json = JsonUtil.toJson(user);

        assertNotNull(json);
        assertTrue(json.contains("\"id\":1"));
        assertTrue(json.contains("\"name\":\"Alice\""));
        assertTrue(json.contains("\"createdAt\":\"2026-11-19 17:30:45\""));
        assertTrue(json.contains("\"birthDate\":\"2026-11-19\""));
        assertTrue(json.contains("\"alarmTime\":\"17:30:45\""));
        assertTrue(json.contains("\"legacyDate\":\"2026-11-19 17:30:45\""));
        // NON_NULL 生效：为 null 的字段不输出
        assertFalse(json.contains("nickname"));
        // Jackson 注解生效：@JsonIgnore 标记的字段不输出
        assertFalse(json.contains("secret"));

        assertNull(JsonUtil.toJson(null));
        assertEquals("plain-text", JsonUtil.toJson("plain-text"));

        Map<String, Object> cycle = new HashMap<>();
        cycle.put("self", cycle);
        assertThrows(IllegalStateException.class, () -> JsonUtil.toJson(cycle));
    }

    @Test
    void testToPrettyJson() {
        SampleUser user = buildSampleUser(2L, "Bob");
        String prettyJson = JsonUtil.toPrettyJson(user);

        assertNotNull(prettyJson);
        assertTrue(prettyJson.contains("\n"));
        assertTrue(prettyJson.contains("\"name\" : \"Bob\""));

        SampleUser parsed = JsonUtil.fromJson(prettyJson, SampleUser.class);
        assertNotNull(parsed);
        assertEquals(2L, parsed.getId());
        assertEquals("Bob", parsed.getName());

        assertNull(JsonUtil.toPrettyJson(null));
        assertEquals("raw-string", JsonUtil.toPrettyJson("raw-string"));

        Map<String, Object> cycle = new HashMap<>();
        cycle.put("self", cycle);
        assertThrows(IllegalStateException.class, () -> JsonUtil.toPrettyJson(cycle));
    }

    @Test
    void testFromJsonWithClass() {
        String json = "{\"id\":1,\"name\":\"Alice\",\"createdAt\":\"2026-11-19 17:30:45\","
                + "\"birthDate\":\"2026-11-19\",\"alarmTime\":\"17:30:45\","
                + "\"legacyDate\":\"2026-11-19 17:30:45\",\"unknownField\":\"ignored\"}";

        SampleUser user = JsonUtil.fromJson(json, SampleUser.class);

        assertNotNull(user);
        assertEquals(1L, user.getId());
        assertEquals("Alice", user.getName());
        assertNull(user.getNickname());
        assertEquals(FIXED_DATE_TIME, user.getCreatedAt());
        assertEquals(FIXED_DATE, user.getBirthDate());
        assertEquals(FIXED_TIME, user.getAlarmTime());
        assertEquals(FIXED_LEGACY_DATE, user.getLegacyDate());

        assertNull(JsonUtil.fromJson(null, SampleUser.class));
        assertNull(JsonUtil.fromJson("", SampleUser.class));
        assertNull(JsonUtil.fromJson("   ", SampleUser.class));
        assertEquals("hello", JsonUtil.fromJson("hello", String.class));

        assertThrows(IllegalArgumentException.class, () -> JsonUtil.fromJson(json, (Class<SampleUser>) null));
        assertThrows(IllegalStateException.class, () -> JsonUtil.fromJson("{invalid-json", SampleUser.class));
    }

    @Test
    void testFromJsonWithTypeReference() {
        SampleResult<List<SampleUser>> origin = new SampleResult<>(
                200, "ok", List.of(buildSampleUser(1L, "Alice"), buildSampleUser(2L, "Bob")));
        String json = JsonUtil.toJson(origin);

        SampleResult<List<SampleUser>> result = JsonUtil.fromJson(
                json, new TypeReference<SampleResult<List<SampleUser>>>() {});

        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals("ok", result.getMessage());
        assertNotNull(result.getData());
        assertEquals(2, result.getData().size());
        assertInstanceOf(SampleUser.class, result.getData().get(0));
        assertEquals("Alice", result.getData().get(0).getName());
        assertEquals("Bob", result.getData().get(1).getName());

        assertNull(JsonUtil.fromJson("  ", new TypeReference<SampleResult<SampleUser>>() {}));
        assertEquals("raw", JsonUtil.fromJson("raw", new TypeReference<String>() {}));

        assertThrows(IllegalArgumentException.class,
                () -> JsonUtil.fromJson(json, (TypeReference<SampleResult<SampleUser>>) null));
        assertThrows(IllegalStateException.class,
                () -> JsonUtil.fromJson("{broken", new TypeReference<SampleResult<SampleUser>>() {}));
    }

    @Test
    void testFromJsonWithJavaType() {
        SampleResult<List<SampleUser>> origin = new SampleResult<>(
                200, "ok", List.of(buildSampleUser(3L, "Charlie")));
        String json = JsonUtil.toJson(origin);

        TypeFactory typeFactory = TypeFactory.defaultInstance();
        JavaType listType = typeFactory.constructCollectionType(List.class, SampleUser.class);
        JavaType resultType = typeFactory.constructParametricType(SampleResult.class, listType);

        SampleResult<List<SampleUser>> result = JsonUtil.fromJson(json, resultType);

        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertEquals(1, result.getData().size());
        assertInstanceOf(SampleUser.class, result.getData().get(0));
        assertEquals("Charlie", result.getData().get(0).getName());

        assertNull(JsonUtil.fromJson(null, resultType));
        assertEquals("text", JsonUtil.fromJson("text", typeFactory.constructType(String.class)));

        assertThrows(IllegalArgumentException.class, () -> JsonUtil.fromJson(json, (JavaType) null));
        assertThrows(IllegalStateException.class, () -> JsonUtil.fromJson("not-json", resultType));
    }

    @Test
    void testFromJsonWithParametrizedClasses() {
        SampleResult<SampleUser> origin = new SampleResult<>(200, "ok", buildSampleUser(10L, "DynamicUser"));
        String json = JsonUtil.toJson(origin);

        // 模拟运行期动态传入 Class<T> 的通用泛型方法调用
        SampleResult<SampleUser> parsed = parseGenericResult(json, SampleUser.class);

        assertNotNull(parsed);
        assertEquals(200, parsed.getCode());
        assertInstanceOf(SampleUser.class, parsed.getData());
        assertEquals(10L, parsed.getData().getId());
        assertEquals("DynamicUser", parsed.getData().getName());

        // 验证多泛型参数场景
        Map<Long, SampleUser> mapOrigin = new LinkedHashMap<>();
        mapOrigin.put(10L, buildSampleUser(10L, "DynamicUser"));
        String mapJson = JsonUtil.toJson(mapOrigin);
        Map<Long, SampleUser> parsedMap = JsonUtil.fromJson(mapJson, Map.class, Long.class, SampleUser.class);
        assertNotNull(parsedMap);
        assertInstanceOf(SampleUser.class, parsedMap.get(10L));
        assertEquals("DynamicUser", parsedMap.get(10L).getName());

        assertNull(JsonUtil.fromJson("", SampleResult.class, SampleUser.class));

        assertThrows(IllegalArgumentException.class,
                () -> JsonUtil.fromJson(json, null, SampleUser.class));
        assertThrows(IllegalArgumentException.class,
                () -> JsonUtil.fromJson(json, SampleResult.class, new Class<?>[0]));
        assertThrows(IllegalArgumentException.class,
                () -> JsonUtil.fromJson(json, SampleResult.class, (Class<?>[]) null));
        assertThrows(IllegalArgumentException.class,
                () -> JsonUtil.fromJson(json, SampleResult.class, (Class<?>) null));
        assertThrows(IllegalStateException.class,
                () -> JsonUtil.fromJson("{bad", SampleResult.class, SampleUser.class));
    }

    @Test
    void testFromJsonToList() {
        List<SampleUser> origin = List.of(buildSampleUser(1L, "Alice"), buildSampleUser(2L, "Bob"));
        String json = JsonUtil.toJson(origin);

        List<SampleUser> users = JsonUtil.fromJsonToList(json, SampleUser.class);

        assertNotNull(users);
        assertEquals(2, users.size());
        assertInstanceOf(SampleUser.class, users.get(0));
        assertEquals("Alice", users.get(0).getName());
        assertEquals("Bob", users.get(1).getName());

        List<String> tags = JsonUtil.fromJsonToList("[\"java\",\"jackson\"]", String.class);
        assertEquals(List.of("java", "jackson"), tags);

        assertNull(JsonUtil.fromJsonToList(null, SampleUser.class));
        assertNull(JsonUtil.fromJsonToList("   ", SampleUser.class));

        assertThrows(IllegalArgumentException.class, () -> JsonUtil.fromJsonToList(json, null));
        assertThrows(IllegalStateException.class,
                () -> JsonUtil.fromJsonToList("{\"not\":\"array\"}", SampleUser.class));
    }

    @Test
    void testFromJsonToMap() {
        String stringKeyJson = "{\"second\":{\"id\":2,\"name\":\"Bob\"},\"first\":{\"id\":1,\"name\":\"Alice\"}}";
        Map<String, SampleUser> stringKeyMap = JsonUtil.fromJsonToMap(stringKeyJson, String.class, SampleUser.class);

        assertNotNull(stringKeyMap);
        assertInstanceOf(LinkedHashMap.class, stringKeyMap);
        assertEquals(List.of("second", "first"), List.copyOf(stringKeyMap.keySet()));
        assertInstanceOf(SampleUser.class, stringKeyMap.get("first"));
        assertEquals("Alice", stringKeyMap.get("first").getName());
        assertEquals("Bob", stringKeyMap.get("second").getName());

        String longKeyJson = "{\"101\":{\"id\":101,\"name\":\"User101\"}}";
        Map<Long, SampleUser> longKeyMap = JsonUtil.fromJsonToMap(longKeyJson, Long.class, SampleUser.class);
        assertNotNull(longKeyMap);
        assertInstanceOf(SampleUser.class, longKeyMap.get(101L));
        assertEquals("User101", longKeyMap.get(101L).getName());

        Map<String, String> simpleMap = JsonUtil.fromJsonToMap("{\"k\":\"v\"}", String.class, String.class);
        assertEquals(Map.of("k", "v"), simpleMap);

        assertNull(JsonUtil.fromJsonToMap(null, String.class, SampleUser.class));
        assertNull(JsonUtil.fromJsonToMap(" ", String.class, SampleUser.class));

        assertThrows(IllegalArgumentException.class,
                () -> JsonUtil.fromJsonToMap(stringKeyJson, null, SampleUser.class));
        assertThrows(IllegalArgumentException.class,
                () -> JsonUtil.fromJsonToMap(stringKeyJson, String.class, null));
        assertThrows(IllegalStateException.class,
                () -> JsonUtil.fromJsonToMap("[1,2,3]", String.class, SampleUser.class));
    }

    private static <T> SampleResult<T> parseGenericResult(String json, Class<T> dataClass) {
        return JsonUtil.fromJson(json, SampleResult.class, dataClass);
    }

    private static SampleUser buildSampleUser(Long id, String name) {
        SampleUser user = new SampleUser();
        user.setId(id);
        user.setName(name);
        user.setNickname(null);
        user.setSecret("top-secret");
        user.setCreatedAt(FIXED_DATE_TIME);
        user.setBirthDate(FIXED_DATE);
        user.setAlarmTime(FIXED_TIME);
        user.setLegacyDate(FIXED_LEGACY_DATE);
        return user;
    }
}
