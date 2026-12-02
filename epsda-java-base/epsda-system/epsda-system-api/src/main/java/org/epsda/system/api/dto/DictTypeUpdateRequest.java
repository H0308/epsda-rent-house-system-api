package org.epsda.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.epsda.system.api.constants.SystemServiceConstants;
import org.epsda.system.api.enums.DictStatus;

/**
 * Created with IntelliJ IDEA.
 * Description: 编辑字典类型请求参数（字典编码创建后只读不可修改）
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:20
 * Package Name: org.epsda.system.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "编辑字典类型请求")
public class DictTypeUpdateRequest {

    @NotBlank(message = "字典名称不能为空")
    @Size(max = SystemServiceConstants.DICT_FIELD_MAX_LENGTH, message = "字典名称长度不能超过 64 位")
    @Schema(description = "字典类型名称", example = "订单状态", requiredMode = Schema.RequiredMode.REQUIRED)
    private String dictName;

    @Schema(description = "启停状态（不传则保持原状态）", example = "ENABLED")
    private DictStatus status;

    @Schema(description = "排序号（越小越靠前，不传则保持原排序）", example = "1")
    private Integer sort;

    @Size(max = SystemServiceConstants.REMARK_MAX_LENGTH, message = "备注长度不能超过 255 位")
    @Schema(description = "备注说明")
    private String remark;
}
