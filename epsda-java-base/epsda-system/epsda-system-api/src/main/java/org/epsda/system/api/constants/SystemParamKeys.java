package org.epsda.system.api.constants;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统内置参数键常量（供各业务微服务读取系统参数时引用）
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 14:00
 * Package Name: org.epsda.system.api.constants
 * Project Name: epsda-java-base
 */
public final class SystemParamKeys {

    /**
     * 系统名称
     */
    public static final String SITE_NAME = "sys.site_name";

    /**
     * 默认头像地址
     */
    public static final String DEFAULT_AVATAR_URL = "sys.default_avatar_url";

    /**
     * 普通用户注册开关（true 开放注册，false 关闭注册）
     */
    public static final String USER_REGISTER_ENABLED = "sys.user_register_enabled";

    /**
     * 验证码邮件正文模板
     */
    public static final String MAIL_VERIFY_CODE_TEMPLATE = "mail.verify_code_template";

    /**
     * 管理员重置密码邮件正文模板
     */
    public static final String MAIL_PASSWORD_RESET_BY_ADMIN_TEMPLATE = "mail.password_reset_by_admin_template";

    /**
     * 本人重置密码邮件正文模板
     */
    public static final String MAIL_PASSWORD_RESET_BY_SELF_TEMPLATE = "mail.password_reset_by_self_template";

    /**
     * 允许经免登录公开接口返回给前端的参数键白名单（新增前端可读参数时在此登记）
     */
    public static final List<String> PUBLIC_KEYS = List.of(SITE_NAME);

    private SystemParamKeys() {
    }
}
