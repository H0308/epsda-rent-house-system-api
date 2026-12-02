package org.epsda.auth.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created with IntelliJ IDEA.
 * Description: 登录方式枚举
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:55
 * Package Name: org.epsda.auth.api.enums
 * Project Name: epsda-java-base
 */
@Getter
@AllArgsConstructor
public enum LoginMethod {

    /** 邮箱 + 密码登录 */
    PASSWORD("邮箱密码登录"),
    /** 邮箱 + 验证码登录 */
    EMAIL_CODE("邮箱验证码登录");

    private final String description;
}
