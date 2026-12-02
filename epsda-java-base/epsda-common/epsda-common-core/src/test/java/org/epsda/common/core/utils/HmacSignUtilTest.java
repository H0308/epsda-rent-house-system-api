package org.epsda.common.core.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Created with IntelliJ IDEA.
 * Description: HmacSignUtil 单元测试
 * Author: EPSDA
 * Date: 2026/11/19
 * Time: 19:02
 * Package Name: org.epsda.common.core.utils
 * Project Name: epsda-java-base
 */
class HmacSignUtilTest {

    private static final String TEST_SECRET = "epsda-gateway-shared-secret";

    @Test
    void testBuildSignPayload() {
        String payload = HmacSignUtil.buildSignPayload(
                "1700000000000", "nonce123", "POST", "/api/user/list");
        assertEquals("1700000000000\nnonce123\nPOST\n/api/user/list", payload);

        assertEquals("\nnonce123\n\n/api/user/list",
                HmacSignUtil.buildSignPayload(null, "nonce123", null, "/api/user/list"));
        assertEquals("\n\n\n", HmacSignUtil.buildSignPayload(null, null, null, null));
    }

    @Test
    void testSign() {
        // RFC 4231 Test Case 2 标准向量校验
        String rfcSignature = HmacSignUtil.sign("what do ya want for nothing?", "Jefe");
        assertEquals("5bdcc146bf60754e6a042426089575c75a003f089d2739839dec58b964ec3843", rfcSignature);

        String payload = HmacSignUtil.buildSignPayload(
                "1700000000000", "nonce123", "GET", "/api/order/1");
        String signature = HmacSignUtil.sign(payload, TEST_SECRET);

        assertEquals(64, signature.length());
        assertTrue(signature.matches("^[0-9a-f]{64}$"));
        assertEquals(signature, HmacSignUtil.sign(payload, TEST_SECRET));
        assertNotEquals(signature, HmacSignUtil.sign(payload + "x", TEST_SECRET));
        assertNotEquals(signature, HmacSignUtil.sign(payload, TEST_SECRET + "x"));

        // payload 为 null 与空字符串结果一致
        assertEquals(HmacSignUtil.sign("", TEST_SECRET), HmacSignUtil.sign(null, TEST_SECRET));

        assertThrows(IllegalArgumentException.class, () -> HmacSignUtil.sign(payload, null));
        assertThrows(IllegalArgumentException.class, () -> HmacSignUtil.sign(payload, ""));
    }

    @Test
    void testVerify() {
        String payload = HmacSignUtil.buildSignPayload(
                "1700000000000", "nonce123", "DELETE", "/api/user/1");
        String signature = HmacSignUtil.sign(payload, TEST_SECRET);

        assertTrue(HmacSignUtil.verify(payload, TEST_SECRET, signature));
        assertTrue(HmacSignUtil.verify(null, TEST_SECRET, HmacSignUtil.sign(null, TEST_SECRET)));

        assertFalse(HmacSignUtil.verify(payload + "-tampered", TEST_SECRET, signature));
        assertFalse(HmacSignUtil.verify(payload, "wrong-secret", signature));
        assertFalse(HmacSignUtil.verify(payload, TEST_SECRET, signature.toUpperCase()));
        assertFalse(HmacSignUtil.verify(payload, TEST_SECRET, "0".repeat(64)));
        assertFalse(HmacSignUtil.verify(payload, TEST_SECRET, null));
        assertFalse(HmacSignUtil.verify(payload, TEST_SECRET, ""));
        assertFalse(HmacSignUtil.verify(payload, null, signature));
        assertFalse(HmacSignUtil.verify(payload, "", signature));
    }
}
