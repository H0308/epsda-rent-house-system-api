package org.epsda.auth.api.constants;

/**
 * Created with IntelliJ IDEA.
 * Description: RBAC 权限标识常量（与初始化 SQL 中的 perm_code 保持一致）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:55
 * Package Name: org.epsda.auth.api.constants
 * Project Name: epsda-java-base
 */
public final class AuthPermissionCodes {

    public static final String ADMIN_LIST = "auth:admin:list";
    public static final String ADMIN_CREATE = "auth:admin:create";
    public static final String ADMIN_UPDATE = "auth:admin:update";
    public static final String ADMIN_DELETE = "auth:admin:delete";
    public static final String ADMIN_STATUS = "auth:admin:status";
    public static final String ADMIN_ROLE = "auth:admin:role";
    public static final String ADMIN_RESET_PASSWORD = "auth:admin:reset-password";

    public static final String USER_LIST = "auth:user:list";
    public static final String USER_UPDATE = "auth:user:update";
    public static final String USER_STATUS = "auth:user:status";
    public static final String USER_DELETE = "auth:user:delete";
    public static final String USER_ROLE = "auth:user:role";
    public static final String USER_RESET_PASSWORD = "auth:user:reset-password";

    public static final String ROLE_LIST = "auth:role:list";
    public static final String ROLE_CREATE = "auth:role:create";
    public static final String ROLE_UPDATE = "auth:role:update";
    public static final String ROLE_DELETE = "auth:role:delete";
    public static final String ROLE_PERM = "auth:role:perm";

    public static final String PERM_LIST = "auth:perm:list";
    public static final String PERM_CREATE = "auth:perm:create";
    public static final String PERM_UPDATE = "auth:perm:update";
    public static final String PERM_DELETE = "auth:perm:delete";

    private AuthPermissionCodes() {
    }
}
