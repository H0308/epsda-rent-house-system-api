package org.epsda.auth.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created with IntelliJ IDEA.
 * Description: 邮箱验证码业务场景枚举
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:55
 * Package Name: org.epsda.auth.api.enums
 * Project Name: epsda-java-base
 */
@Getter
@AllArgsConstructor
public enum VerifyCodeScene {

    /** 邮箱验证码登录 */
    LOGIN("login", "登录验证码"),
    /** 普通用户注册 */
    REGISTER("register", "注册验证码"),
    /** 密码重置 */
    RESET_PASSWORD("reset_password", "重置密码验证码");

    private final String code;
    private final String title;
}
