package org.epsda.auth.api.constants;

/**
 * Created with IntelliJ IDEA.
 * Description: 用户鉴权与 RBAC 模块业务常量定义
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:55
 * Package Name: org.epsda.auth.api.constants
 * Project Name: epsda-java-base
 */
public final class AuthConstants {

    /**
     * 管理员内置超级管理员角色编码
     */
    public static final String SUPER_ADMIN_ROLE_CODE = "SUPER_ADMIN";

    /**
     * 普通用户默认内置角色编码
     */
    public static final String DEFAULT_USER_ROLE_CODE = "USER";

    /**
     * 全量通配权限标识
     */
    public static final String ALL_PERMISSION = "*:*:*";

    /**
     * 权限通配符字符
     */
    public static final String PERMISSION_WILDCARD = "*";

    /**
     * 顶级权限节点父 ID
     */
    public static final long ROOT_PERMISSION_PARENT_ID = 0L;

    /**
     * 默认排序值
     */
    public static final int DEFAULT_SORT = 0;

    /**
     * 默认页码
     */
    public static final long DEFAULT_PAGE_NUM = 1L;

    /**
     * 默认每页条数
     */
    public static final long DEFAULT_PAGE_SIZE = 10L;

    /**
     * 允许的最大每页条数
     */
    public static final long MAX_PAGE_SIZE = 100L;

    /**
     * 邮箱数字验证码长度
     */
    public static final int VERIFY_CODE_LENGTH = 6;

    /**
     * 邮箱数字验证码上界（配合 SecureRandom 生成 6 位数字）
     */
    public static final int VERIFY_CODE_BOUND = 1_000_000;

    /**
     * 邮箱验证码格式模板（固定 6 位左补零）
     */
    public static final String VERIFY_CODE_FORMAT = "%06d";

    /**
     * 邮箱验证码有效期（秒）：5 分钟
     */
    public static final long VERIFY_CODE_EXPIRE_SECONDS = 300L;

    /**
     * 邮箱验证码发送冷却时长（秒）：60 秒
     */
    public static final long VERIFY_CODE_COOLDOWN_SECONDS = 60L;

    /**
     * 单邮箱单日验证码发送次数上限
     */
    public static final long VERIFY_CODE_DAILY_LIMIT = 20L;

    /**
     * 单个验证码最大允许校验失败次数
     */
    public static final long VERIFY_CODE_MAX_ATTEMPTS = 5L;

    /**
     * 密码登录最大连续失败次数
     */
    public static final long PASSWORD_MAX_FAIL_COUNT = 5L;

    /**
     * 密码连续错误后的锁定时间（秒）：15 分钟
     */
    public static final long PASSWORD_LOCK_SECONDS = 900L;

    /**
     * 角色与权限列表 Redis 缓存有效期（秒）：2 小时
     */
    public static final long PERMISSION_CACHE_TTL_SECONDS = 7200L;

    /**
     * 密码最小长度
     */
    public static final int PASSWORD_MIN_LENGTH = 8;

    /**
     * 密码最大长度
     */
    public static final int PASSWORD_MAX_LENGTH = 64;

    /**
     * 重置密码时生成的默认随机密码长度
     */
    public static final int RANDOM_PASSWORD_LENGTH = 12;

    /**
     * 后台重置同一账号密码的冷却时间（秒）：60 秒
     */
    public static final long PASSWORD_RESET_COOLDOWN_SECONDS = 60L;

    /**
     * 随机密码大写字母字符集（剔除易混淆字符 I、O）
     */
    public static final String RANDOM_PASSWORD_UPPER_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ";

    /**
     * 随机密码小写字母字符集（剔除易混淆字符 l、o）
     */
    public static final String RANDOM_PASSWORD_LOWER_CHARS = "abcdefghijkmnpqrstuvwxyz";

    /**
     * 随机密码数字字符集（剔除易混淆字符 0、1）
     */
    public static final String RANDOM_PASSWORD_DIGIT_CHARS = "23456789";

    /**
     * 随机密码全量字符集（大写字母 + 小写字母 + 数字）
     */
    public static final String RANDOM_PASSWORD_ALL_CHARS =
            RANDOM_PASSWORD_UPPER_CHARS + RANDOM_PASSWORD_LOWER_CHARS + RANDOM_PASSWORD_DIGIT_CHARS;

    /**
     * 用户名最大长度
     */
    public static final int USERNAME_MAX_LENGTH = 64;

    /**
     * 昵称最大长度
     */
    public static final int NICKNAME_MAX_LENGTH = 64;

    /**
     * 邮箱最大长度
     */
    public static final int EMAIL_MAX_LENGTH = 128;

    /**
     * 角色编码/名称最大长度
     */
    public static final int ROLE_FIELD_MAX_LENGTH = 64;

    /**
     * 权限标识最大长度
     */
    public static final int PERMISSION_CODE_MAX_LENGTH = 128;

    /**
     * 备注最大长度
     */
    public static final int REMARK_MAX_LENGTH = 255;

    /**
     * 系统默认头像访问地址
     */
    public static final String DEFAULT_AVATAR_URL =
            "https://epsda-java-base-bucket.oss-cn-hangzhou.aliyuncs.com/default_avatar.png";

    /**
     * 头像单文件允许的最大字节数（5 MB）
     */
    public static final long AVATAR_MAX_SIZE_BYTES = 5L * 1024L * 1024L;

    /**
     * 管理员头像在阿里云 OSS 中的存储目录前缀
     */
    public static final String ADMIN_AVATAR_OSS_DIR = "avatar/admin";

    /**
     * 普通用户头像在阿里云 OSS 中的存储目录前缀
     */
    public static final String USER_AVATAR_OSS_DIR = "avatar/user";

    /**
     * 默认系统名称（系统参数 sys.site_name 未配置或读取失败时使用）
     */
    public static final String DEFAULT_SITE_NAME = "epsda-java-base";

    /**
     * 邮件主题格式模板（第一个占位符为系统名称，第二个为邮件标题）
     */
    public static final String MAIL_SUBJECT_FORMAT = "【%s】%s";

    /**
     * 密码重置通知邮件标题
     */
    public static final String MAIL_PASSWORD_RESET_TITLE = "密码重置通知";

    /**
     * 邮件模板占位符匹配正则（形如 {code}，分组 1 为变量名）
     */
    public static final String MAIL_PLACEHOLDER_REGEX = "\\{(\\w+)\\}";

    /**
     * 邮件模板占位符格式（参数为变量名）
     */
    public static final String MAIL_PLACEHOLDER_FORMAT = "{%s}";

    /**
     * 邮件模板变量：系统名称
     */
    public static final String MAIL_VAR_SITE_NAME = "siteName";

    /**
     * 邮件模板变量：验证码场景名称
     */
    public static final String MAIL_VAR_SCENE = "scene";

    /**
     * 邮件模板变量：验证码
     */
    public static final String MAIL_VAR_CODE = "code";

    /**
     * 邮件模板变量：验证码有效分钟数
     */
    public static final String MAIL_VAR_MINUTES = "minutes";

    /**
     * 邮件模板变量：新随机密码
     */
    public static final String MAIL_VAR_PASSWORD = "password";

    /**
     * 默认验证码邮件模板（系统参数 mail.verify_code_template 不可用时使用）
     */
    public static final String DEFAULT_MAIL_VERIFY_CODE_TEMPLATE =
            "您好，您的{scene}为：{code}，有效期 {minutes} 分钟，请勿泄露给他人。";

    /**
     * 默认管理员重置密码邮件模板（系统参数 mail.password_reset_by_admin_template 不可用时使用）
     */
    public static final String DEFAULT_MAIL_PASSWORD_RESET_BY_ADMIN_TEMPLATE =
            "您好，管理员已为您重置登录密码，您的新随机密码为：{password}。"
                    + "为保障账号安全，请使用该密码登录后尽快前往个人中心修改密码，切勿泄露给他人。";

    /**
     * 默认本人重置密码邮件模板（系统参数 mail.password_reset_by_self_template 不可用时使用）
     */
    public static final String DEFAULT_MAIL_PASSWORD_RESET_BY_SELF_TEMPLATE =
            "您好，您的账号密码已重置成功，您的新随机密码为：{password}。"
                    + "为保障账号安全，请使用该密码登录后尽快前往个人中心修改密码，切勿泄露给他人。";

    /**
     * 邮箱验证码有效期分钟换算基数
     */
    public static final long SECONDS_PER_MINUTE = 60L;

    /**
     * 人机验证码挑战标识最大长度
     */
    public static final int CAPTCHA_ID_MAX_LENGTH = 128;

    /**
     * 人机验证码一次性票据最大长度
     */
    public static final int CAPTCHA_TOKEN_MAX_LENGTH = 64;

    /**
     * 人机验证码挑战有效期（秒）
     */
    public static final long CAPTCHA_CHALLENGE_EXPIRE_SECONDS = 120L;

    /**
     * 人机验证码一次性票据有效期（秒）
     */
    public static final long CAPTCHA_TICKET_EXPIRE_SECONDS = 120L;

    /**
     * 人机验证码挑战接口 IP 限流时间窗口（秒）
     */
    public static final long CAPTCHA_CHALLENGE_RATE_WINDOW_SECONDS = 60L;

    /**
     * 人机验证码挑战接口单 IP 窗口内最大请求次数
     */
    public static final long CAPTCHA_CHALLENGE_RATE_LIMIT = 30L;

    /**
     * 普通用户密码登录触发风险人机验证的连续失败阈值
     */
    public static final long CAPTCHA_USER_RISK_FAIL_THRESHOLD = 2L;

    /**
     * 同源 IP 密码登录触发风险人机验证的连续失败阈值
     */
    public static final long CAPTCHA_IP_RISK_FAIL_THRESHOLD = 5L;

    /**
     * 同源 IP 密码登录失败统计时间窗口（秒）
     */
    public static final long CAPTCHA_IP_RISK_WINDOW_SECONDS = 900L;

    /**
     * 滑动拼图缺口校验容错比例
     */
    public static final float CAPTCHA_SLIDER_TOLERANT = 0.025F;

    /**
     * 滑动轨迹点集合最大允许长度
     */
    public static final int CAPTCHA_TRACK_MAX_SIZE = 2000;

    /**
     * 背景图渲染尺寸校验下限（像素）
     */
    public static final int CAPTCHA_BG_IMAGE_MIN_SIZE = 50;

    /**
     * 背景图渲染尺寸校验上限（像素）
     */
    public static final int CAPTCHA_BG_IMAGE_MAX_SIZE = 2000;

    /**
     * 滑块模板图渲染尺寸校验下限（像素）
     */
    public static final int CAPTCHA_TEMPLATE_IMAGE_MIN_SIZE = 10;

    /**
     * 滑块模板图渲染尺寸校验上限（像素）
     */
    public static final int CAPTCHA_TEMPLATE_IMAGE_MAX_SIZE = 1000;

    /**
     * 自定义滑块背景图 classpath 扫描路径模式
     */
    public static final String CAPTCHA_CUSTOM_BACKGROUND_PATTERN = "classpath*:captcha/slider/*.{jpg,jpeg,png}";

    private AuthConstants() {
    }
}
