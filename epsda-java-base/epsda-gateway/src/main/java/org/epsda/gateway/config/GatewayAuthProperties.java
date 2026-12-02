package org.epsda.gateway.config;

import lombok.Data;
import org.epsda.common.security.constants.SecurityConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 网关统一鉴权白名单配置属性
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:52
 * Package Name: org.epsda.gateway.config
 * Project Name: epsda-java-base
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "gateway.auth")
public class GatewayAuthProperties {

    /**
     * 无需登录即可访问的白名单路径集合
     */
    private List<String> whiteList = defaultWhiteList();

    private static List<String> defaultWhiteList() {
        List<String> list = new ArrayList<>();
        list.add(SecurityConstants.API_AUTH_PUBLIC_PATTERN);
        list.add(SecurityConstants.API_PUBLIC_PATTERN);
        list.addAll(SecurityConstants.SWAGGER_WHITE_LIST);
        return list;
    }
}
