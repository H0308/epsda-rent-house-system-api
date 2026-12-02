package org.epsda.common.core.utils;

import org.epsda.common.domain.constants.CoreConstants;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Created with IntelliJ IDEA.
 * Description: HMAC-SHA256 动态签名与验签工具类
 * Author: EPSDA
 * Date: 2026/11/19
 * Time: 19:02
 * Package Name: org.epsda.common.core.utils
 * Project Name: epsda-java-base
 */
public final class HmacSignUtil {

    private HmacSignUtil() {
    }

    /**
     * 按固定顺序拼接待签名原文
     *
     * @param timestamp 毫秒时间戳字符串
     * @param nonce     随机串
     * @param method    HTTP 请求方法
     * @param path      请求路径
     * @return 拼接后的签名原文
     */
    public static String buildSignPayload(String timestamp, String nonce, String method, String path) {
        return safeStr(timestamp)
                + CoreConstants.PAYLOAD_DELIMITER
                + safeStr(nonce)
                + CoreConstants.PAYLOAD_DELIMITER
                + safeStr(method)
                + CoreConstants.PAYLOAD_DELIMITER
                + safeStr(path);
    }

    /**
     * 使用 HmacSHA256 对原文进行签名并返回 64 位小写十六进制字符串
     *
     * @param payload 签名原文
     * @param secret  共享签名密钥
     * @return 小写十六进制签名字符串
     * @throws IllegalArgumentException 密钥为 {@code null} 或空字符串时抛出
     * @throws IllegalStateException    签名计算失败时抛出
     */
    public static String sign(String payload, String secret) {
        if (secret == null || secret.isEmpty()) {
            throw new IllegalArgumentException("HMAC secret must not be empty");
        }
        try {
            Mac mac = Mac.getInstance(CoreConstants.HMAC_SHA256);
            SecretKeySpec keySpec = new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8),
                    CoreConstants.HMAC_SHA256
            );
            mac.init(keySpec);
            byte[] signBytes = mac.doFinal(safeStr(payload).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(signBytes);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("Failed to compute HMAC-SHA256 signature", e);
        }
    }

    /**
     * 常量时间校验 HMAC 签名是否合法，防止计时攻击
     *
     * @param payload   签名原文
     * @param secret    共享签名密钥
     * @param signature 待校验的签名字符串
     * @return 校验是否通过
     */
    public static boolean verify(String payload, String secret, String signature) {
        if (signature == null || signature.isEmpty() || secret == null || secret.isEmpty()) {
            return false;
        }
        String expected = sign(payload, secret);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8)
        );
    }

    private static String safeStr(String value) {
        return value == null ? "" : value;
    }
}
