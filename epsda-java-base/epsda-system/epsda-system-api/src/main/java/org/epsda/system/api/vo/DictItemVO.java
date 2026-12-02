package org.epsda.system.api.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Created with IntelliJ IDEA.
 * Description: 字典项管理视图对象
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:22
 * Package Name: org.epsda.system.api.vo
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "字典项详细信息")
public class DictItemVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "字典项 ID")
    private Long id;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "所属字典类型 ID")
    private Long dictTypeId;

    @Schema(description = "所属字典编码")
    private String dictCode;

    @Schema(description = "展示标签文案")
    private String itemLabel;

    @Schema(description = "业务存储值")
    private String itemValue;

    @Schema(description = "前端展示标签语义（primary/success/info/warning/danger，空串为默认）")
    private String tagType;

    @Schema(description = "是否为该字典类型下的默认选项")
    private Boolean defaultItem;

    @Schema(description = "排序号")
    private Integer sort;

    @Schema(description = "状态（0 禁用，1 正常）")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
