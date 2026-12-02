package org.epsda.common.domain.constants;

/**
 * Created with IntelliJ IDEA.
 * Description: 网关模块常量定义
 * Author: EPSDA
 * Date: 2026/11/19
 * Time: 19:02
 * Package Name: org.epsda.common.domain.constants
 * Project Name: epsda-java-base
 */
public record GatewayConstants() {

    /**
     * 请求头：网关生成签名时的毫秒时间戳
     */
    public static final String HEADER_TIMESTAMP = "X-Gateway-Timestamp";

    /**
     * 请求头：网关生成的随机 Nonce，用于防重放攻击
     */
    public static final String HEADER_NONCE = "X-Gateway-Nonce";

    /**
     * 请求头：网关生成的 HMAC 动态签名值
     */
    public static final String HEADER_SIGNATURE = "X-Gateway-Signature";

    /**
     * 认证过滤器执行顺序：在签名过滤器与路由转发之前执行
     */
    public static final int AUTH_FILTER_ORDER = -100;

    /**
     * 签名过滤器执行顺序：在认证过滤器与 StripPrefix 之后、RouteToRequestUrlFilter（10000）之前执行
     */
    public static final int FILTER_ORDER = 500;

    /**
     * 网关 HMAC 防重放 Nonce Redis Key 前缀
     */
    public static final String HMAC_NONCE_KEY_PREFIX = "gateway:hmac:nonce:";

    /**
     * 网关 HMAC 默认签名有效期（毫秒）：5 分钟
     */
    public static final long DEFAULT_HMAC_EXPIRE_MILLIS = 300_000L;
}
