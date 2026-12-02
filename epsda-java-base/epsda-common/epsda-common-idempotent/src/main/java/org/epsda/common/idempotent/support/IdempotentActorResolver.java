package org.epsda.common.idempotent.support;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Created with IntelliJ IDEA.
 * Description: 防重操作人标识解析扩展接口（用于与具体鉴权框架解耦）
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 10:00
 * Package Name: org.epsda.common.idempotent.support
 * Project Name: epsda-java-base
 */
@FunctionalInterface
public interface IdempotentActorResolver {

    /**
     * 解析当前请求的操作人唯一标识（如 {@code admin:1} 或 {@code user:2}）
     *
     * @param request 当前 HTTP 请求（可能为 {@code null}）
     * @return 已登录操作人标识；未登录或无法识别时返回 {@code null}
     */
    String resolveActor(HttpServletRequest request);
}
