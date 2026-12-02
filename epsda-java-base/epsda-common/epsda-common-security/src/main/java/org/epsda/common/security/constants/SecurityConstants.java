package org.epsda.common.security.constants;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 公共安全鉴权模块常量定义
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:50
 * Package Name: org.epsda.common.security.constants
 * Project Name: epsda-java-base
 */
public final class SecurityConstants {

    /**
     * 管理员账号体系标识
     */
    public static final String LOGIN_TYPE_ADMIN = "admin";

    /**
     * 普通用户账号体系标识
     */
    public static final String LOGIN_TYPE_USER = "user";

    /**
     * 所有业务接口统一路径前缀
     */
    public static final String API_PATH_PREFIX = "/api";

    /**
     * 所有业务接口路径通配符
     */
    public static final String API_ALL_PATTERN = "/api/**";

    /**
     * 公开认证接口路径通配符
     */
    public static final String API_AUTH_PUBLIC_PATTERN = "/api/auth/**";

    /**
     * 免登录公开只读接口路径通配符
     */
    public static final String API_PUBLIC_PATTERN = "/api/public/**";

    /**
     * 管理员接口路径通配符
     */
    public static final String API_ADMIN_PATTERN = "/api/admin/**";

    /**
     * 普通用户接口路径通配符
     */
    public static final String API_APP_PATTERN = "/api/app/**";

    /**
     * 角色缓存 Redis Key 前缀
     */
    public static final String ROLE_CACHE_KEY_PREFIX = "auth:roles:";

    /**
     * 权限缓存 Redis Key 前缀
     */
    public static final String PERM_CACHE_KEY_PREFIX = "auth:perms:";

    /**
     * 缓存 Key 分隔符
     */
    public static final String KEY_SEPARATOR = ":";

    /**
     * 超级管理员内置角色编码
     */
    public static final String SUPER_ADMIN_ROLE_CODE = "SUPER_ADMIN";

    /**
     * 全量通配权限标识
     */
    public static final String ALL_PERMISSION = "*:*:*";

    /**
     * 网关防重放 Nonce 占位值
     */
    public static final String NONCE_MARKER_VALUE = "1";

    /**
     * SaSession 属性键：账号邮箱快照（供操作日志等旁路模块零跨服务读取）
     */
    public static final String SESSION_KEY_ACCOUNT_EMAIL = "accountEmail";

    /**
     * SaSession 属性键：账号昵称快照
     */
    public static final String SESSION_KEY_ACCOUNT_NICKNAME = "accountNickname";

    /**
     * 下游网关 HMAC 验签过滤器顺序（优先于常规业务拦截器执行）
     */
    public static final int GATEWAY_HMAC_FILTER_ORDER = -200;

    /**
     * 接口文档相关白名单路径
     */
    public static final List<String> SWAGGER_WHITE_LIST = List.of(
            "/doc.html",
            "/v3/api-docs/**",
            "/webjars/**",
            "/swagger-resources/**",
            "/favicon.ico"
    );

    private SecurityConstants() {
    }

    /**
     * 拼接账号角色集合缓存 Key
     *
     * @param accountType 账号体系类型
     * @param accountId   账号 ID
     * @return Redis Key
     */
    public static String buildRoleCacheKey(String accountType, Object accountId) {
        return ROLE_CACHE_KEY_PREFIX + accountType + KEY_SEPARATOR + accountId;
    }

    /**
     * 拼接账号权限集合缓存 Key
     *
     * @param accountType 账号体系类型
     * @param accountId   账号 ID
     * @return Redis Key
     */
    public static String buildPermCacheKey(String accountType, Object accountId) {
        return PERM_CACHE_KEY_PREFIX + accountType + KEY_SEPARATOR + accountId;
    }
}
