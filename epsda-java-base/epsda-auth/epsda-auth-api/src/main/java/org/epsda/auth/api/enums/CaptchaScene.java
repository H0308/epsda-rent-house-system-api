package org.epsda.auth.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created with IntelliJ IDEA.
 * Description: 人机行为验证码业务场景枚举
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 11:30
 * Package Name: org.epsda.auth.api.enums
 * Project Name: epsda-java-base
 */
@Getter
@AllArgsConstructor
public enum CaptchaScene {

    /** 管理员登录 */
    ADMIN_LOGIN("admin_login", "管理员登录"),
    /** 普通用户登录 */
    USER_LOGIN("user_login", "普通用户登录"),
    /** 发送邮箱验证码 */
    SEND_EMAIL_CODE("send_email_code", "发送邮箱验证码");

    private final String code;
    private final String description;
}
