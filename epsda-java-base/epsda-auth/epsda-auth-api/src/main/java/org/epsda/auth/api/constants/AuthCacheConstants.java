package org.epsda.auth.api.constants;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Created with IntelliJ IDEA.
 * Description: 用户鉴权模块 Redis 缓存 Key 常量与构造工具
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:55
 * Package Name: org.epsda.auth.api.constants
 * Project Name: epsda-java-base
 */
public final class AuthCacheConstants {

    private static final String SEPARATOR = ":";
    private static final DateTimeFormatter COMPACT_DATE_FORMATTER = DateTimeFormatter.BASIC_ISO_DATE;

    /**
     * 邮箱验证码 Key 前缀
     */
    public static final String VERIFY_CODE_PREFIX = "auth:code:";

    /**
     * 邮箱验证码校验失败次数 Key 前缀
     */
    public static final String VERIFY_CODE_ATTEMPT_PREFIX = "auth:code:attempt:";

    /**
     * 邮箱验证码发送冷却 Key 前缀
     */
    public static final String VERIFY_CODE_COOLDOWN_PREFIX = "auth:code:cooldown:";

    /**
     * 单邮箱单日发送次数 Key 前缀
     */
    public static final String VERIFY_CODE_DAILY_PREFIX = "auth:code:daily:";

    /**
     * 密码登录失败次数 Key 前缀
     */
    public static final String PASSWORD_FAIL_PREFIX = "auth:login:fail:";

    /**
     * 后台密码重置防抖冷却 Key 前缀
     */
    public static final String PASSWORD_RESET_COOLDOWN_PREFIX = "auth:pwd:reset:cooldown:";

    /**
     * 人机验证码底层挑战 Key 前缀（由 tianai-captcha 自动拼接 ":id"）
     */
    public static final String CAPTCHA_CHALLENGE_PREFIX = "auth:captcha:challenge";

    /**
     * 人机验证码挑战场景元数据 Key 前缀
     */
    public static final String CAPTCHA_CHALLENGE_META_PREFIX = "auth:captcha:meta:";

    /**
     * 人机验证码一次性通过票据 Key 前缀
     */
    public static final String CAPTCHA_TICKET_PREFIX = "auth:captcha:ticket:";

    /**
     * 人机验证码挑战接口单 IP 限流 Key 前缀
     */
    public static final String CAPTCHA_CHALLENGE_RATE_PREFIX = "auth:captcha:rate:";

    /**
     * 登录失败同源 IP 风险计数 Key 前缀
     */
    public static final String LOGIN_IP_FAIL_PREFIX = "auth:login:ip-fail:";

    /**
     * 冷却占位值
     */
    public static final String COOLDOWN_MARKER = "1";

    private AuthCacheConstants() {
    }

    public static String buildVerifyCodeKey(String accountType, String scene, String normalizedEmail) {
        return VERIFY_CODE_PREFIX + accountType + SEPARATOR + scene + SEPARATOR + normalizedEmail;
    }

    public static String buildVerifyCodeAttemptKey(String accountType, String scene, String normalizedEmail) {
        return VERIFY_CODE_ATTEMPT_PREFIX + accountType + SEPARATOR + scene + SEPARATOR + normalizedEmail;
    }

    public static String buildVerifyCodeCooldownKey(String accountType, String scene, String normalizedEmail) {
        return VERIFY_CODE_COOLDOWN_PREFIX + accountType + SEPARATOR + scene + SEPARATOR + normalizedEmail;
    }

    public static String buildVerifyCodeDailyKey(String normalizedEmail, LocalDate date) {
        return VERIFY_CODE_DAILY_PREFIX + COMPACT_DATE_FORMATTER.format(date) + SEPARATOR + normalizedEmail;
    }

    public static String buildPasswordFailKey(String accountType, String normalizedEmail) {
        return PASSWORD_FAIL_PREFIX + accountType + SEPARATOR + normalizedEmail;
    }

    public static String buildPasswordResetCooldownKey(String accountType, Long accountId) {
        return PASSWORD_RESET_COOLDOWN_PREFIX + accountType + SEPARATOR + accountId;
    }

    public static String buildCaptchaChallengeMetaKey(String captchaId) {
        return CAPTCHA_CHALLENGE_META_PREFIX + captchaId;
    }

    public static String buildCaptchaTicketKey(String captchaToken) {
        return CAPTCHA_TICKET_PREFIX + captchaToken;
    }

    public static String buildCaptchaChallengeRateKey(String clientIp) {
        return CAPTCHA_CHALLENGE_RATE_PREFIX + clientIp;
    }

    public static String buildLoginIpFailKey(String accountType, String clientIp) {
        return LOGIN_IP_FAIL_PREFIX + accountType + SEPARATOR + clientIp;
    }
}
