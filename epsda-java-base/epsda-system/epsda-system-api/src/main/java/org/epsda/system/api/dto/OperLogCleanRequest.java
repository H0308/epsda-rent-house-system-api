package org.epsda.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.epsda.system.api.constants.SystemServiceConstants;

/**
 * Created with IntelliJ IDEA.
 * Description: 按保留天数虚拟清理历史操作日志请求参数
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:10
 * Package Name: org.epsda.system.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "按保留天数虚拟清理历史操作日志请求")
public class OperLogCleanRequest {

    @NotNull(message = "清理保留天数不能为空")
    @Min(value = SystemServiceConstants.OPER_LOG_MIN_RETENTION_DAYS, message = "清理保留天数不能小于 1 天")
    @Max(value = SystemServiceConstants.OPER_LOG_MAX_RETENTION_DAYS, message = "清理保留天数不能超过 3650 天")
    @Schema(description = "保留最近天数（虚拟删除早于该天数的历史操作日志）", requiredMode = Schema.RequiredMode.REQUIRED, example = "90")
    private Integer retentionDays;
}
