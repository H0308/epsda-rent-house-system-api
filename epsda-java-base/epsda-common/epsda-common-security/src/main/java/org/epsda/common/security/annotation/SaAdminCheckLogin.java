package org.epsda.common.security.annotation;

import cn.dev33.satoken.annotation.SaCheckLogin;
import org.epsda.common.security.constants.SecurityConstants;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Created with IntelliJ IDEA.
 * Description: 管理员登录态校验组合注解
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:50
 * Package Name: org.epsda.common.security.annotation
 * Project Name: epsda-java-base
 */
@SaCheckLogin(type = SecurityConstants.LOGIN_TYPE_ADMIN)
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
public @interface SaAdminCheckLogin {
}
