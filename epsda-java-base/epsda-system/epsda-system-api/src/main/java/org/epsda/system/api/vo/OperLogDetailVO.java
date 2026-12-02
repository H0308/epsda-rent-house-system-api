package org.epsda.system.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * Created with IntelliJ IDEA.
 * Description: 操作日志完整详情视图对象
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:11
 * Package Name: org.epsda.system.api.vo
 * Project Name: epsda-java-base
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "操作日志完整详情")
public class OperLogDetailVO extends OperLogPageVO {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "全局事件标识")
    private String eventId;

    @Schema(description = "后端控制器方法签名")
    private String methodName;

    @Schema(description = "客户端 User-Agent")
    private String userAgent;

    @Schema(description = "脱敏后的请求入参 JSON")
    private String requestParams;

    @Schema(description = "脱敏后的响应摘要 JSON")
    private String responseResult;

    @Schema(description = "失败异常原因摘要")
    private String errorMessage;

    @Schema(description = "日志落库时间")
    private LocalDateTime createTime;
}
