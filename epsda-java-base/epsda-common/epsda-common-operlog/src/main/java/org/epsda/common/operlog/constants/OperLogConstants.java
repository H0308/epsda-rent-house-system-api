package org.epsda.common.operlog.constants;

import org.springframework.core.Ordered;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 公共操作日志采集模块常量定义
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:00
 * Package Name: org.epsda.common.operlog.constants
 * Project Name: epsda-java-base
 */
public final class OperLogConstants {

    /**
     * 配置属性前缀
     */
    public static final String CONFIG_PREFIX = "epsda.operlog";

    /**
     * 操作日志切面执行顺序（位于防重切面外层，确保记录每次拦截审计）
     */
    public static final int ASPECT_ORDER = Ordered.HIGHEST_PRECEDENCE + 100;

    /**
     * 操作日志默认 RabbitMQ 队列名称
     */
    public static final String DEFAULT_QUEUE_NAME = "epsda.operlog.record";

    /**
     * 操作日志 RabbitMQ 队列 Bean 名称
     */
    public static final String QUEUE_BEAN_NAME = "epsdaOperLogQueue";

    /**
     * 公共异步线程池 Bean 名称（对齐 epsda-common-core）
     */
    public static final String THREAD_POOL_BEAN_NAME = "threadPoolTaskExecutor";

    /**
     * 默认交换机名称（直投队列）
     */
    public static final String DEFAULT_EXCHANGE = "";

    /**
     * 操作结果状态：失败
     */
    public static final int STATUS_FAIL = 0;

    /**
     * 操作结果状态：成功
     */
    public static final int STATUS_SUCCESS = 1;

    /**
     * 未认证操作人账号体系标识
     */
    public static final String OPERATOR_TYPE_ANONYMOUS = "anonymous";

    /**
     * 敏感字段脱敏掩码
     */
    public static final String SENSITIVE_MASK = "******";

    /**
     * 超长文本截断后缀
     */
    public static final String TRUNCATE_SUFFIX = "...(truncated)";

    /**
     * 默认请求参数最大保留字符数
     */
    public static final int DEFAULT_MAX_PARAM_LENGTH = 4000;

    /**
     * 默认响应结果最大保留字符数
     */
    public static final int DEFAULT_MAX_RESULT_LENGTH = 2000;

    /**
     * 默认错误信息最大保留字符数
     */
    public static final int DEFAULT_MAX_ERROR_LENGTH = 1000;

    /**
     * User-Agent 最大保留字符数
     */
    public static final int MAX_USER_AGENT_LENGTH = 512;

    /**
     * 请求路径与方法签名最大保留字符数
     */
    public static final int MAX_PATH_OR_METHOD_LENGTH = 255;

    /**
     * 默认空字符串
     */
    public static final String EMPTY_STRING = "";

    /**
     * 未知来源服务名称兜底值
     */
    public static final String UNKNOWN_SERVICE_NAME = "unknown-service";

    /**
     * 链路追踪请求头
     */
    public static final String HEADER_TRACE_ID = "X-Trace-Id";

    /**
     * 客户端 User-Agent 请求头
     */
    public static final String HEADER_USER_AGENT = "User-Agent";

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

    /**
     * OpenAPI Operation 注解全限定名（无强依赖反射探测，用于缺省操作标题回退）
     */
    public static final String SWAGGER_OPERATION_ANNOTATION = "io.swagger.v3.oas.annotations.Operation";

    /**
     * OpenAPI Operation 注解 summary 方法名
     */
    public static final String SWAGGER_OPERATION_SUMMARY_METHOD = "summary";

    /**
     * 默认需要脱敏处理的敏感字段名称集合（匹配时忽略大小写、下划线与短横线）
     */
    public static final List<String> DEFAULT_SENSITIVE_FIELDS = List.of(
            "password",
            "oldPassword",
            "newPassword",
            "confirmPassword",
            "pwd",
            "secret",
            "token",
            "tokenValue",
            "accessToken",
            "refreshToken",
            "authorization",
            "verifyCode",
            "captcha"
    );

    private OperLogConstants() {
    }
}
