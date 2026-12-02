package org.epsda.system.api.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Created with IntelliJ IDEA.
 * Description: 操作日志列表分页视图对象（排除大文本报文列，提升分页查询性能）
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:11
 * Package Name: org.epsda.system.api.vo
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "操作日志列表项信息")
public class OperLogPageVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "操作日志 ID")
    private Long id;

    @Schema(description = "请求链路追踪标识")
    private String traceId;

    @Schema(description = "来源微服务名称")
    private String serviceName;

    @Schema(description = "业务模块名称")
    private String module;

    @Schema(description = "操作描述")
    private String title;

    @Schema(description = "操作类型编码")
    private String operType;

    @Schema(description = "操作人账号体系（admin / user / anonymous）")
    private String operatorType;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "操作人账号 ID")
    private Long operatorId;

    @Schema(description = "操作人账号快照（登录邮箱）")
    private String operatorAccount;

    @Schema(description = "操作人展示名称快照（昵称）")
    private String operatorName;

    @Schema(description = "HTTP 请求方法")
    private String requestMethod;

    @Schema(description = "HTTP 请求路径")
    private String requestUri;

    @Schema(description = "客户端 IP 地址")
    private String clientIp;

    @Schema(description = "操作结果状态（1 成功，0 失败）")
    private Integer status;

    @Schema(description = "失败错误码")
    private String errorCode;

    @Schema(description = "接口执行耗时（毫秒）")
    private Long costMs;

    @Schema(description = "实际操作时间")
    private LocalDateTime operateTime;
}
