package org.epsda.common.security.config;

import lombok.Data;
import org.epsda.common.domain.constants.GatewayConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Created with IntelliJ IDEA.
 * Description: 下游微服务网关 HMAC 签名校验配置属性（与网关侧 gateway.hmac 前缀对齐）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:52
 * Package Name: org.epsda.common.security.config
 * Project Name: epsda-java-base
 */
@Data
@ConfigurationProperties(prefix = "gateway.hmac")
public class GatewayHmacVerifyProperties {

    /**
     * 是否开启下游网关 HMAC 签名校验，默认开启
     */
    private boolean enabled = true;

    /**
     * 网关与下游服务共享的 HMAC 签名密钥
     */
    private String secret;

    /**
     * 签名有效时间窗口（毫秒），默认 5 分钟
     */
    private long expireMillis = GatewayConstants.DEFAULT_HMAC_EXPIRE_MILLIS;
}
