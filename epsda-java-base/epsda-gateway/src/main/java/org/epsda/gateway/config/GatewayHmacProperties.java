package org.epsda.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * Created with IntelliJ IDEA.
 * Description: 网关 HMAC 动态签名配置属性
 * Author: EPSDA
 * Date: 2026/11/17
 * Time: 20:00
 * Package Name: org.epsda.gateway.config
 * Project Name: epsda-java-base
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "gateway.hmac")
public class GatewayHmacProperties {

    /**
     * 是否开启 HMAC 动态签名
     */
    private Boolean enabled;

    /**
     * 网关与下游服务共享的 HMAC 签名密钥
     */
    private String secret;

    /**
     * 签名有效期（毫秒）
     */
    private Long expireMillis;
}
