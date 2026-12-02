package org.epsda.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.epsda.system.api.constants.SystemServiceConstants;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 批量虚拟删除操作日志请求参数
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:10
 * Package Name: org.epsda.system.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "批量虚拟删除操作日志请求")
public class OperLogBatchDeleteRequest {

    @NotEmpty(message = "待删除的操作日志 ID 列表不能为空")
    @Size(max = SystemServiceConstants.OPER_LOG_MAX_BATCH_DELETE_IDS, message = "单次最多批量删除 100 条操作日志")
    @Schema(description = "待删除的操作日志 ID 列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<@NotNull(message = "操作日志 ID 不能为空") Long> ids;
}
