package org.epsda.system.service.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.epsda.common.mybatisplus.entity.BaseAuditEntity;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统操作日志实体（对应 tb_oper_log，遵循全局表前缀与虚拟删除配置）
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:17
 * Package Name: org.epsda.system.service.entity
 * Project Name: epsda-java-base
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OperLog extends BaseAuditEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 全局事件唯一标识
     */
    private String eventId;

    /**
     * 链路追踪标识
     */
    private String traceId;

    /**
     * 来源微服务名称
     */
    private String serviceName;

    /**
     * 业务模块名称
     */
    private String module;

    /**
     * 操作描述
     */
    private String title;

    /**
     * 操作类型编码
     */
    private String operType;

    /**
     * 操作人账号体系（admin / user / anonymous）
     */
    private String operatorType;

    /**
     * 操作人账号 ID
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
     * 后端控制器方法签名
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
     * 脱敏截断后的请求入参 JSON
     */
    private String requestParams;

    /**
     * 脱敏截断后的响应摘要 JSON
     */
    private String responseResult;

    /**
     * 操作结果状态（0 失败，1 成功）
     */
    private Integer status;

    /**
     * 失败错误码
     */
    private String errorCode;

    /**
     * 失败异常原因摘要
     */
    private String errorMessage;

    /**
     * 接口执行耗时（毫秒）
     */
    private Long costMs;

    /**
     * 实际操作发生时间
     */
    private LocalDateTime operateTime;
}
