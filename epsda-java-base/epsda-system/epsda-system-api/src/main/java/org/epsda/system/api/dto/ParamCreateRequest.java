package org.epsda.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.epsda.system.api.constants.SystemServiceConstants;
import org.epsda.system.api.enums.ParamValueType;

/**
 * Created with IntelliJ IDEA.
 * Description: 新增系统参数请求参数
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 10:00
 * Package Name: org.epsda.system.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "新增系统参数请求")
public class ParamCreateRequest {

    @NotBlank(message = "参数键不能为空")
    @Pattern(
            regexp = SystemServiceConstants.PARAM_KEY_PATTERN,
            message = "参数键须以小写字母开头，仅包含小写字母、数字、下划线和点号，长度 2-64 位"
    )
    @Schema(description = "参数键（创建后不可修改）", example = "sys.site_name", requiredMode = Schema.RequiredMode.REQUIRED)
    private String paramKey;

    @NotBlank(message = "参数名称不能为空")
    @Size(max = SystemServiceConstants.PARAM_NAME_MAX_LENGTH, message = "参数名称长度不能超过 64 位")
    @Schema(description = "参数名称", example = "系统名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String paramName;

    @NotNull(message = "参数值不能为空")
    @Size(max = SystemServiceConstants.PARAM_VALUE_MAX_LENGTH, message = "参数值长度不能超过 1024 位")
    @Schema(description = "参数值（需符合值类型格式）", example = "epsda-java-base", requiredMode = Schema.RequiredMode.REQUIRED)
    private String paramValue;

    @NotNull(message = "参数值类型不能为空")
    @Schema(description = "参数值类型（创建后不可修改）", example = "STRING", requiredMode = Schema.RequiredMode.REQUIRED)
    private ParamValueType valueType;

    @Size(max = SystemServiceConstants.REMARK_MAX_LENGTH, message = "备注长度不能超过 255 位")
    @Schema(description = "备注说明", example = "用于邮件主题前缀与前端页面标题")
    private String remark;
}
