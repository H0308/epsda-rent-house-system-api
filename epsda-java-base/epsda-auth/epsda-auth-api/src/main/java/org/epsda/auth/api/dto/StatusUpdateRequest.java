package org.epsda.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.epsda.auth.api.enums.EnableStatus;

/**
 * Created with IntelliJ IDEA.
 * Description: 启停状态更新请求参数
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:58
 * Package Name: org.epsda.auth.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "状态更新请求")
public class StatusUpdateRequest {

    @NotNull(message = "目标状态不能为空")
    @Schema(description = "目标状态（ENABLED 启用，DISABLED 禁用）", requiredMode = Schema.RequiredMode.REQUIRED)
    private EnableStatus status;
}
