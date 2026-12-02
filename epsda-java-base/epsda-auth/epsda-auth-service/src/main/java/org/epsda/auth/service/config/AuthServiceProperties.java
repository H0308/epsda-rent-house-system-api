package org.epsda.auth.service.config;

import lombok.Data;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.api.enums.CaptchaMode;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Created with IntelliJ IDEA.
 * Description: 鉴权服务业务安全策略与初始超管配置属性
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:05
 * Package Name: org.epsda.auth.service.config
 * Project Name: epsda-java-base
 */
@Data
@Component
@ConfigurationProperties(prefix = "epsda.auth")
public class AuthServiceProperties {

    /**
     * 邮箱验证码有效期（秒）
     */
    private long verifyCodeExpireSeconds = AuthConstants.VERIFY_CODE_EXPIRE_SECONDS;

    /**
     * 邮箱验证码发送冷却时间（秒）
     */
    private long verifyCodeCooldownSeconds = AuthConstants.VERIFY_CODE_COOLDOWN_SECONDS;

    /**
     * 单邮箱单日发送验证码次数上限
     */
    private long verifyCodeDailyLimit = AuthConstants.VERIFY_CODE_DAILY_LIMIT;

    /**
     * 单个验证码最大允许输错次数
     */
    private long verifyCodeMaxAttempts = AuthConstants.VERIFY_CODE_MAX_ATTEMPTS;

    /**
     * 密码连续失败锁定阈值
     */
    private long passwordMaxFailCount = AuthConstants.PASSWORD_MAX_FAIL_COUNT;

    /**
     * 密码失败锁定时间（秒）
     */
    private long passwordLockSeconds = AuthConstants.PASSWORD_LOCK_SECONDS;

    /**
     * 角色与权限 Redis 缓存有效期（秒）
     */
    private long permissionCacheTtlSeconds = AuthConstants.PERMISSION_CACHE_TTL_SECONDS;

    /**
     * 默认头像访问地址
     */
    private String defaultAvatarUrl = AuthConstants.DEFAULT_AVATAR_URL;

    /**
     * 头像单文件最大字节数（默认 5 MB）
     */
    private long avatarMaxSizeBytes = AuthConstants.AVATAR_MAX_SIZE_BYTES;

    /**
     * 重置密码时生成的随机密码长度（默认 12 位）
     */
    private int randomPasswordLength = AuthConstants.RANDOM_PASSWORD_LENGTH;

    /**
     * 后台重置同一账号密码的防抖冷却时间（秒，默认 60 秒）
     */
    private long passwordResetCooldownSeconds = AuthConstants.PASSWORD_RESET_COOLDOWN_SECONDS;

    /**
     * 首次启动超级管理员幂等初始化配置
     */
    private InitAdminProperties initAdmin = new InitAdminProperties();

    /**
     * 人机行为验证码策略与阈值配置
     */
    private CaptchaProperties captcha = new CaptchaProperties();

    /**
     * 解析有效的默认头像地址（配置为空时回退至系统常量）
     *
     * @return 默认头像地址
     */
    public String resolveDefaultAvatarUrl() {
        return StringUtils.hasText(defaultAvatarUrl) ? defaultAvatarUrl.trim() : AuthConstants.DEFAULT_AVATAR_URL;
    }

    /**
     * 解析有效的头像单文件最大字节数（配置非法时回退至系统常量）
     *
     * @return 允许的最大字节数
     */
    public long resolveAvatarMaxSizeBytes() {
        return avatarMaxSizeBytes > 0L ? avatarMaxSizeBytes : AuthConstants.AVATAR_MAX_SIZE_BYTES;
    }

    /**
     * 解析有效的随机密码长度（配置越界时回退至系统常量）
     *
     * @return 随机密码长度
     */
    public int resolveRandomPasswordLength() {
        if (randomPasswordLength < AuthConstants.PASSWORD_MIN_LENGTH
                || randomPasswordLength > AuthConstants.PASSWORD_MAX_LENGTH) {
            return AuthConstants.RANDOM_PASSWORD_LENGTH;
        }
        return randomPasswordLength;
    }

    /**
     * 解析有效的后台重置密码冷却秒数（配置非法时回退至系统常量）
     *
     * @return 冷却秒数
     */
    public long resolvePasswordResetCooldownSeconds() {
        return passwordResetCooldownSeconds > 0L
                ? passwordResetCooldownSeconds
                : AuthConstants.PASSWORD_RESET_COOLDOWN_SECONDS;
    }

    @Data
    public static class InitAdminProperties {

        /**
         * 初始超管邮箱
         */
        private String email;

        /**
         * 初始超管用户名
         */
        private String username;

        /**
         * 初始超管明文密码（仅通过环境变量注入，入库前 BCrypt 加密）
         */
        private String password;

        /**
         * 初始超管昵称
         */
        private String nickname = "超级管理员";
    }

    @Data
    public static class CaptchaProperties {

        /**
         * 是否启用人机行为验证码总开关
         */
        private Boolean enabled = Boolean.TRUE;

        /**
         * 管理员登录场景触发模式（默认始终开启）
         */
        private CaptchaMode adminLoginMode = CaptchaMode.ALWAYS;

        /**
         * 普通用户登录场景触发模式（默认风险阶梯触发）
         */
        private CaptchaMode userLoginMode = CaptchaMode.RISK_BASED;

        /**
         * 发送邮箱验证码场景触发模式（默认始终开启）
         */
        private CaptchaMode sendEmailCodeMode = CaptchaMode.ALWAYS;

        /**
         * 邮箱验证码登录提交步骤是否要求二次人机验证（默认关闭，仅在发码步骤拦截）
         */
        private Boolean emailCodeLoginRequired = Boolean.FALSE;

        /**
         * 挑战有效期（秒）
         */
        private long challengeExpireSeconds = AuthConstants.CAPTCHA_CHALLENGE_EXPIRE_SECONDS;

        /**
         * 一次性通过票据有效期（秒）
         */
        private long ticketExpireSeconds = AuthConstants.CAPTCHA_TICKET_EXPIRE_SECONDS;

        /**
         * 挑战生成接口单 IP 限流窗口（秒）
         */
        private long challengeRateWindowSeconds = AuthConstants.CAPTCHA_CHALLENGE_RATE_WINDOW_SECONDS;

        /**
         * 挑战生成接口单 IP 窗口内最大次数
         */
        private long challengeRateLimit = AuthConstants.CAPTCHA_CHALLENGE_RATE_LIMIT;

        /**
         * 用户风险阶梯触发阈值（同账号连续密码失败次数）
         */
        private long userRiskFailThreshold = AuthConstants.CAPTCHA_USER_RISK_FAIL_THRESHOLD;

        /**
         * IP 风险阶梯触发阈值（同源 IP 连续密码失败次数）
         */
        private long ipRiskFailThreshold = AuthConstants.CAPTCHA_IP_RISK_FAIL_THRESHOLD;

        /**
         * IP 风险失败计数时间窗口（秒）
         */
        private long ipRiskWindowSeconds = AuthConstants.CAPTCHA_IP_RISK_WINDOW_SECONDS;

        /**
         * 滑动拼图校验容错比例
         */
        private float sliderTolerant = AuthConstants.CAPTCHA_SLIDER_TOLERANT;

        /**
         * 自定义滑块背景图 classpath 扫描路径模式
         */
        private String customBackgroundPattern = AuthConstants.CAPTCHA_CUSTOM_BACKGROUND_PATTERN;

        public boolean isCaptchaEnabled() {
            return !Boolean.FALSE.equals(enabled);
        }

        public CaptchaMode resolveAdminLoginMode() {
            return adminLoginMode != null ? adminLoginMode : CaptchaMode.ALWAYS;
        }

        public CaptchaMode resolveUserLoginMode() {
            return userLoginMode != null ? userLoginMode : CaptchaMode.RISK_BASED;
        }

        public CaptchaMode resolveSendEmailCodeMode() {
            return sendEmailCodeMode != null ? sendEmailCodeMode : CaptchaMode.ALWAYS;
        }

        public boolean resolveEmailCodeLoginRequired() {
            return Boolean.TRUE.equals(emailCodeLoginRequired);
        }

        public long resolveChallengeExpireSeconds() {
            return challengeExpireSeconds > 0L
                    ? challengeExpireSeconds
                    : AuthConstants.CAPTCHA_CHALLENGE_EXPIRE_SECONDS;
        }

        public long resolveTicketExpireSeconds() {
            return ticketExpireSeconds > 0L
                    ? ticketExpireSeconds
                    : AuthConstants.CAPTCHA_TICKET_EXPIRE_SECONDS;
        }

        public long resolveChallengeRateWindowSeconds() {
            return challengeRateWindowSeconds > 0L
                    ? challengeRateWindowSeconds
                    : AuthConstants.CAPTCHA_CHALLENGE_RATE_WINDOW_SECONDS;
        }

        public long resolveChallengeRateLimit() {
            return challengeRateLimit > 0L
                    ? challengeRateLimit
                    : AuthConstants.CAPTCHA_CHALLENGE_RATE_LIMIT;
        }

        public long resolveUserRiskFailThreshold() {
            return userRiskFailThreshold > 0L
                    ? userRiskFailThreshold
                    : AuthConstants.CAPTCHA_USER_RISK_FAIL_THRESHOLD;
        }

        public long resolveIpRiskFailThreshold() {
            return ipRiskFailThreshold > 0L
                    ? ipRiskFailThreshold
                    : AuthConstants.CAPTCHA_IP_RISK_FAIL_THRESHOLD;
        }

        public long resolveIpRiskWindowSeconds() {
            return ipRiskWindowSeconds > 0L
                    ? ipRiskWindowSeconds
                    : AuthConstants.CAPTCHA_IP_RISK_WINDOW_SECONDS;
        }

        public float resolveSliderTolerant() {
            return sliderTolerant > 0F && sliderTolerant < 1F
                    ? sliderTolerant
                    : AuthConstants.CAPTCHA_SLIDER_TOLERANT;
        }

        public String resolveCustomBackgroundPattern() {
            return StringUtils.hasText(customBackgroundPattern)
                    ? customBackgroundPattern.trim()
                    : AuthConstants.CAPTCHA_CUSTOM_BACKGROUND_PATTERN;
        }
    }
}
