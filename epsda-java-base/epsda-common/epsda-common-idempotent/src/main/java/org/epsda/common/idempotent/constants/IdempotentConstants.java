package org.epsda.common.idempotent.constants;

import org.springframework.core.Ordered;

/**
 * Created with IntelliJ IDEA.
 * Description: 公共防重复提交与幂等模块常量定义
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 10:00
 * Package Name: org.epsda.common.idempotent.constants
 * Project Name: epsda-java-base
 */
public final class IdempotentConstants {

    /**
     * 配置属性前缀
     */
    public static final String CONFIG_PREFIX = "epsda.idempotent";

    /**
     * 默认 Redis 防重 Key 前缀
     */
    public static final String DEFAULT_KEY_PREFIX = "epsda:idempotent:";

    /**
     * 默认防重复提交时间窗口（毫秒）
     */
    public static final long DEFAULT_INTERVAL_MS = 3000L;

    /**
     * 预留严格幂等请求头名称
     */
    public static final String DEFAULT_HEADER_NAME = "Idempotency-Key";

    /**
     * 防重切面执行顺序（位于操作日志切面内层，确保拦截异常可被审计记录）
     */
    public static final int ASPECT_ORDER = Ordered.HIGHEST_PRECEDENCE + 200;

    /**
     * Redis Key 分隔符
     */
    public static final String KEY_SEPARATOR = ":";

    /**
     * 路由与参数拼接分隔符
     */
    public static final String ROUTE_PAYLOAD_SEPARATOR = "|";

    /**
     * 全局互斥场景操作人维度占位标识
     */
    public static final String ACTOR_GLOBAL = "global";

    /**
     * 未登录请求按客户端 IP 隔离时的操作人前缀
     */
    public static final String ACTOR_IP_PREFIX = "ip:";

    /**
     * 无法解析操作人与客户端 IP 时的兜底标识
     */
    public static final String ACTOR_ANONYMOUS = "anonymous";

    /**
     * 未知来源服务名称兜底值
     */
    public static final String UNKNOWN_SERVICE_NAME = "unknown-service";

    /**
     * 空入参或空表达式结果摘要占位符
     */
    public static final String EMPTY_DIGEST_PLACEHOLDER = "empty";

    /**
     * 摘要哈希算法名称
     */
    public static final String HASH_ALGORITHM_SHA256 = "SHA-256";

    /**
     * 默认空字符串
     */
    public static final String EMPTY_STRING = "";

    /**
     * 代理链客户端 IP 请求头
     */
    public static final String HEADER_X_FORWARDED_FOR = "X-Forwarded-For";

    /**
     * Nginx 常见真实客户端 IP 请求头
     */
    public static final String HEADER_X_REAL_IP = "X-Real-IP";

    /**
     * 代理客户端 IP 请求头
     */
    public static final String HEADER_PROXY_CLIENT_IP = "Proxy-Client-IP";

    /**
     * WebLogic 代理客户端 IP 请求头
     */
    public static final String HEADER_WL_PROXY_CLIENT_IP = "WL-Proxy-Client-IP";

    /**
     * 代理头无效 IP 占位值
     */
    public static final String UNKNOWN_IP = "unknown";

    /**
     * IPv6 本机回环地址
     */
    public static final String IPV6_LOOPBACK = "0:0:0:0:0:0:0:1";

    /**
     * IPv4 本机回环地址
     */
    public static final String IPV4_LOOPBACK = "127.0.0.1";

    private IdempotentConstants() {
    }
}
