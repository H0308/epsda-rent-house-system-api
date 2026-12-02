package org.epsda.gateway.config;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.exception.DisableServiceException;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.router.SaHttpMethod;
import cn.dev33.satoken.router.SaRouter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.epsda.common.core.utils.JsonUtil;
import org.epsda.common.domain.constants.GatewayConstants;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.domain.response.ResultWrapper;
import org.epsda.common.security.constants.SecurityConstants;
import org.epsda.common.security.core.StpKit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 网关层 Sa-Token 多账号统一登录态校验与默认拒绝兜底配置
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:52
 * Package Name: org.epsda.gateway.config
 * Project Name: epsda-java-base
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class GatewaySaTokenConfig {

    private final GatewayAuthProperties gatewayAuthProperties;

    /**
     * 注册网关全局认证过滤器：
     * 1. 放行 OPTIONS 预检请求与白名单路径；
     * 2. /api/admin/** 校验管理员登录态，/api/app/** 校验普通用户登录态；
     * 3. 其余落入 /api/** 且未归属任何账号体系前缀的接口默认拒绝（返回 403）。
     *
     * @return {@link SaReactorFilter} 实例
     */
    @Bean
    @Order(GatewayConstants.AUTH_FILTER_ORDER)
    public SaReactorFilter saReactorFilter() {
        StpKit.registerAll();

        SaReactorFilter filter = new SaReactorFilter()
                .addInclude(SecurityConstants.API_ALL_PATTERN);

        List<String> whiteList = gatewayAuthProperties.getWhiteList();
        if (whiteList != null && !whiteList.isEmpty()) {
            filter.setExcludeList(whiteList);
        }

        return filter
                .setAuth(obj -> {
                    SaRouter.match(SaHttpMethod.OPTIONS).stop();
                    SaRouter.match(SecurityConstants.API_ADMIN_PATTERN, r -> StpKit.ADMIN.checkLogin()).stop();
                    SaRouter.match(SecurityConstants.API_APP_PATTERN, r -> StpKit.USER.checkLogin()).stop();

                    String requestPath = SaHolder.getRequest().getRequestPath();
                    log.warn("网关拦截未归属账号体系前缀且不在白名单中的接口请求，路径：{}", requestPath);
                    throw new NotPermissionException(requestPath);
                })
                .setError(this::handleAuthError);
    }

    private String handleAuthError(Throwable throwable) {
        ResultCode resultCode;
        if (throwable instanceof NotLoginException) {
            resultCode = ResultCode.UNAUTHENTICATED;
        } else if (throwable instanceof NotPermissionException
                || throwable instanceof NotRoleException
                || throwable instanceof DisableServiceException) {
            resultCode = ResultCode.FORBIDDEN;
        } else {
            log.error("网关鉴权过滤器发生异常", throwable);
            resultCode = ResultCode.SYSTEM_ERROR;
        }
        SaHolder.getResponse().setStatus(resultCode.httpStatusValue());
        SaHolder.getResponse().setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        return JsonUtil.toJson(ResultWrapper.fail(resultCode));
    }
}
