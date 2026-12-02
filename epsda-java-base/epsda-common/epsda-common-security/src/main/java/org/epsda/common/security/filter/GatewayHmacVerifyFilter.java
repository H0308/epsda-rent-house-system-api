package org.epsda.common.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.epsda.common.core.utils.HmacSignUtil;
import org.epsda.common.core.utils.JsonUtil;
import org.epsda.common.domain.constants.GatewayConstants;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.domain.response.ResultWrapper;
import org.epsda.common.security.config.GatewayHmacVerifyProperties;
import org.epsda.common.security.constants.SecurityConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Created with IntelliJ IDEA.
 * Description: 下游微服务网关 HMAC 动态签名与防重放校验过滤器
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:52
 * Package Name: org.epsda.common.security.filter
 * Project Name: epsda-java-base
 */
public class GatewayHmacVerifyFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(GatewayHmacVerifyFilter.class);
    private static final String API_PREFIX_WITH_SLASH = SecurityConstants.API_PATH_PREFIX + "/";

    private final GatewayHmacVerifyProperties properties;
    private final NonceReplayChecker nonceReplayChecker;

    public GatewayHmacVerifyFilter(GatewayHmacVerifyProperties properties, NonceReplayChecker nonceReplayChecker) {
        this.properties = properties;
        this.nonceReplayChecker = nonceReplayChecker;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!properties.isEnabled()) {
            return true;
        }
        String path = request.getRequestURI();
        return !(SecurityConstants.API_PATH_PREFIX.equals(path) || path.startsWith(API_PREFIX_WITH_SLASH));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String secret = properties.getSecret();
        if (!StringUtils.hasText(secret)) {
            LOGGER.error("已开启网关 HMAC 验签，但未配置有效的 gateway.hmac.secret");
            writeForbidden(response);
            return;
        }

        String timestamp = request.getHeader(GatewayConstants.HEADER_TIMESTAMP);
        String nonce = request.getHeader(GatewayConstants.HEADER_NONCE);
        String signature = request.getHeader(GatewayConstants.HEADER_SIGNATURE);
        if (!StringUtils.hasText(timestamp) || !StringUtils.hasText(nonce) || !StringUtils.hasText(signature)) {
            writeForbidden(response);
            return;
        }

        long requestTime;
        try {
            requestTime = Long.parseLong(timestamp);
        } catch (NumberFormatException ex) {
            writeForbidden(response);
            return;
        }

        long expireMillis = properties.getExpireMillis() > 0
                ? properties.getExpireMillis()
                : GatewayConstants.DEFAULT_HMAC_EXPIRE_MILLIS;
        if (Math.abs(System.currentTimeMillis() - requestTime) > expireMillis) {
            writeForbidden(response);
            return;
        }

        String payload = HmacSignUtil.buildSignPayload(timestamp, nonce, request.getMethod(), request.getRequestURI());
        if (!HmacSignUtil.verify(payload, secret, signature)) {
            writeForbidden(response);
            return;
        }

        if (nonceReplayChecker != null && !nonceReplayChecker.tryAcquire(nonce, expireMillis)) {
            writeForbidden(response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void writeForbidden(HttpServletResponse response) throws IOException {
        ResultCode resultCode = ResultCode.AUTH_GATEWAY_SIGNATURE_INVALID;
        response.setStatus(resultCode.httpStatusValue());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(JsonUtil.toJson(ResultWrapper.fail(resultCode)));
    }
}
