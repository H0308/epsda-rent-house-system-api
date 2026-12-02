package org.epsda.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.epsda.system.api.enums.DictStatus;

/**
 * Created with IntelliJ IDEA.
 * Description: 字典启停状态更新请求参数
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:20
 * Package Name: org.epsda.system.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "字典状态更新请求")
public class DictStatusUpdateRequest {

    @NotNull(message = "目标状态不能为空")
    @Schema(description = "目标状态（ENABLED 启用，DISABLED 禁用）", requiredMode = Schema.RequiredMode.REQUIRED)
    private DictStatus status;
}
