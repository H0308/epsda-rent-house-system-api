package org.epsda.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.epsda.system.api.constants.SystemServiceConstants;
import org.epsda.system.api.enums.DictStatus;

/**
 * Created with IntelliJ IDEA.
 * Description: 新增字典类型请求参数
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:20
 * Package Name: org.epsda.system.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "新增字典类型请求")
public class DictTypeCreateRequest {

    @NotBlank(message = "字典编码不能为空")
    @Pattern(
            regexp = SystemServiceConstants.DICT_CODE_PATTERN,
            message = "字典编码须以小写字母开头，仅包含小写字母、数字和下划线，长度 2-64 位"
    )
    @Schema(description = "字典唯一编码（创建后不可修改）", example = "order_status", requiredMode = Schema.RequiredMode.REQUIRED)
    private String dictCode;

    @NotBlank(message = "字典名称不能为空")
    @Size(max = SystemServiceConstants.DICT_FIELD_MAX_LENGTH, message = "字典名称长度不能超过 64 位")
    @Schema(description = "字典类型名称", example = "订单状态", requiredMode = Schema.RequiredMode.REQUIRED)
    private String dictName;

    @Schema(description = "启停状态（默认 ENABLED）", example = "ENABLED")
    private DictStatus status;

    @Schema(description = "排序号（越小越靠前，默认 0）", example = "1")
    private Integer sort;

    @Size(max = SystemServiceConstants.REMARK_MAX_LENGTH, message = "备注长度不能超过 255 位")
    @Schema(description = "备注说明", example = "用于订单流转状态展示与校验")
    private String remark;
}
