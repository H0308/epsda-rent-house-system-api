package org.epsda.common.idempotent.support;

import jakarta.servlet.http.HttpServletRequest;
import org.epsda.common.idempotent.constants.IdempotentConstants;
import org.springframework.util.StringUtils;

/**
 * Created with IntelliJ IDEA.
 * Description: Servlet 请求客户端真实 IP 解析工具（供未登录接口防重维度的回退使用）
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 10:00
 * Package Name: org.epsda.common.idempotent.support
 * Project Name: epsda-java-base
 */
public final class IdempotentClientIpResolver {

    private static final String COMMA = ",";

    private IdempotentClientIpResolver() {
    }

    /**
     * 按常见代理转发请求头顺序提取客户端 IP，并归一化 IPv6 回环地址
     *
     * @param request 当前 HTTP 请求
     * @return 客户端 IP，无法解析时返回空字符串
     */
    public static String resolve(HttpServletRequest request) {
        if (request == null) {
            return IdempotentConstants.EMPTY_STRING;
        }
        String ip = extractFirstValidIp(request.getHeader(IdempotentConstants.HEADER_X_FORWARDED_FOR));
        if (!StringUtils.hasText(ip)) {
            ip = extractFirstValidIp(request.getHeader(IdempotentConstants.HEADER_X_REAL_IP));
        }
        if (!StringUtils.hasText(ip)) {
            ip = extractFirstValidIp(request.getHeader(IdempotentConstants.HEADER_PROXY_CLIENT_IP));
        }
        if (!StringUtils.hasText(ip)) {
            ip = extractFirstValidIp(request.getHeader(IdempotentConstants.HEADER_WL_PROXY_CLIENT_IP));
        }
        if (!StringUtils.hasText(ip)) {
            ip = request.getRemoteAddr();
        }
        if (!StringUtils.hasText(ip)) {
            return IdempotentConstants.EMPTY_STRING;
        }
        ip = ip.trim();
        return IdempotentConstants.IPV6_LOOPBACK.equals(ip) ? IdempotentConstants.IPV4_LOOPBACK : ip;
    }

    private static String extractFirstValidIp(String headerValue) {
        if (!StringUtils.hasText(headerValue)) {
            return null;
        }
        for (String segment : headerValue.split(COMMA)) {
            String candidate = segment.trim();
            if (StringUtils.hasText(candidate) && !IdempotentConstants.UNKNOWN_IP.equalsIgnoreCase(candidate)) {
                return candidate;
            }
        }
        return null;
    }
}
