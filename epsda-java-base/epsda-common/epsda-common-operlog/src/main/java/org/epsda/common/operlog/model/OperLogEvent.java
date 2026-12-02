package org.epsda.common.operlog.model;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Created with IntelliJ IDEA.
 * Description: 跨微服务异步传输的操作日志消息事件
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:01
 * Package Name: org.epsda.common.operlog.model
 * Project Name: epsda-java-base
 */
@Data
public class OperLogEvent implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 全局唯一事件标识（用作 RabbitMQ messageId 与消费端幂等去重键）
     */
    private String eventId;

    /**
     * 请求链路追踪标识（优先取 X-Trace-Id，回退网关 X-Gateway-Nonce）
     */
    private String traceId;

    /**
     * 来源微服务名称（spring.application.name）
     */
    private String serviceName;

    /**
     * 业务模块名称
     */
    private String module;

    /**
     * 操作标题或描述
     */
    private String title;

    /**
     * 操作类型编码（对应 OperType.code）
     */
    private String operType;

    /**
     * 操作人账号体系（admin / user / anonymous）
     */
    private String operatorType;

    /**
     * 操作人账号 ID（未登录场景为空）
     */
    private Long operatorId;

    /**
     * 操作人账号快照（登录邮箱）
     */
    private String operatorAccount;

    /**
     * 操作人展示名称快照（昵称）
     */
    private String operatorName;

    /**
     * HTTP 请求方法
     */
    private String requestMethod;

    /**
     * HTTP 请求路径
     */
    private String requestUri;

    /**
     * 后端目标控制器方法签名
     */
    private String methodName;

    /**
     * 客户端 IP 地址
     */
    private String clientIp;

    /**
     * 客户端 User-Agent
     */
    private String userAgent;

    /**
     * 脱敏并截断后的请求入参 JSON
     */
    private String requestParams;

    /**
     * 脱敏并截断后的响应结果摘要 JSON
     */
    private String responseResult;

    /**
     * 操作结果状态（1 成功，0 失败）
     */
    private Integer status;

    /**
     * 失败时的业务或系统错误码
     */
    private String errorCode;

    /**
     * 失败时的错误原因摘要
     */
    private String errorMessage;

    /**
     * 接口执行耗时（毫秒）
     */
    private Long costMs;

    /**
     * 实际操作发生时间（以业务服务受理时刻为准）
     */
    private LocalDateTime operateTime;
}
