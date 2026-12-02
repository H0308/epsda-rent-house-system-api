package org.epsda.auth.api.constants;

/**
 * Created with IntelliJ IDEA.
 * Description: 鉴权模块所有接口统一路径常量（全部以 /api 开头）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:55
 * Package Name: org.epsda.auth.api.constants
 * Project Name: epsda-java-base
 */
public final class AuthApiPaths {

    /**
     * 公开认证接口基础路径
     */
    public static final String PUBLIC_BASE = "/api/auth";

    /**
     * 公开人机安全验证接口基础路径
     */
    public static final String PUBLIC_CAPTCHA_BASE = PUBLIC_BASE + "/captcha";

    /**
     * 管理员会话与基础认证路径
     */
    public static final String ADMIN_AUTH_BASE = "/api/admin/auth";

    /**
     * 普通用户会话与个人中心路径
     */
    public static final String APP_AUTH_BASE = "/api/app/auth";

    /**
     * 管理员账号管理路径
     */
    public static final String ADMIN_ACCOUNTS_BASE = "/api/admin/auth/admins";

    /**
     * 普通用户管理路径
     */
    public static final String ADMIN_USERS_BASE = "/api/admin/auth/users";

    /**
     * 角色管理路径
     */
    public static final String ADMIN_ROLES_BASE = "/api/admin/auth/roles";

    /**
     * 权限与菜单管理路径
     */
    public static final String ADMIN_PERMISSIONS_BASE = "/api/admin/auth/permissions";

    private AuthApiPaths() {
    }
}
