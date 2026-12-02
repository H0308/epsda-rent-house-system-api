package org.epsda.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.epsda.system.api.constants.SystemServiceConstants;

/**
 * Created with IntelliJ IDEA.
 * Description: 编辑系统参数请求参数（参数键与值类型创建后只读不可修改）
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 10:00
 * Package Name: org.epsda.system.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "编辑系统参数请求")
public class ParamUpdateRequest {

    @NotBlank(message = "参数名称不能为空")
    @Size(max = SystemServiceConstants.PARAM_NAME_MAX_LENGTH, message = "参数名称长度不能超过 64 位")
    @Schema(description = "参数名称", example = "系统名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String paramName;

    @NotNull(message = "参数值不能为空")
    @Size(max = SystemServiceConstants.PARAM_VALUE_MAX_LENGTH, message = "参数值长度不能超过 1024 位")
    @Schema(description = "参数值（需符合原有值类型格式）", example = "epsda-java-base", requiredMode = Schema.RequiredMode.REQUIRED)
    private String paramValue;

    @Size(max = SystemServiceConstants.REMARK_MAX_LENGTH, message = "备注长度不能超过 255 位")
    @Schema(description = "备注说明（不传则保持原备注）")
    private String remark;
}
