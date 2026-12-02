package org.epsda.system.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.epsda.system.api.constants.SystemServiceConstants;
import org.epsda.system.api.enums.DictStatus;
import org.epsda.system.api.enums.DictTagType;

/**
 * Created with IntelliJ IDEA.
 * Description: 编辑字典项请求参数
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:20
 * Package Name: org.epsda.system.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "编辑字典项请求")
public class DictItemUpdateRequest {

    @NotBlank(message = "字典项标签不能为空")
    @Size(max = SystemServiceConstants.DICT_FIELD_MAX_LENGTH, message = "字典项标签长度不能超过 64 位")
    @Schema(description = "展示标签文案", example = "已完成", requiredMode = Schema.RequiredMode.REQUIRED)
    private String itemLabel;

    @NotBlank(message = "字典项值不能为空")
    @Size(max = SystemServiceConstants.DICT_FIELD_MAX_LENGTH, message = "字典项值长度不能超过 64 位")
    @Schema(description = "业务存储值（同字典类型下唯一）", example = "FINISHED", requiredMode = Schema.RequiredMode.REQUIRED)
    private String itemValue;

    @Schema(description = "前端展示标签语义（PRIMARY/SUCCESS/INFO/WARNING/DANGER，不传或置空为默认样式）", example = "SUCCESS")
    private DictTagType tagType;

    @Schema(description = "是否设为该字典类型下的默认项（不传则保持原设置）", example = "false")
    private Boolean defaultItem;

    @Schema(description = "排序号（越小越靠前，不传则保持原排序）", example = "1")
    private Integer sort;

    @Schema(description = "启停状态（不传则保持原状态）", example = "ENABLED")
    private DictStatus status;

    @Size(max = SystemServiceConstants.REMARK_MAX_LENGTH, message = "备注长度不能超过 255 位")
    @Schema(description = "备注说明")
    private String remark;
}
