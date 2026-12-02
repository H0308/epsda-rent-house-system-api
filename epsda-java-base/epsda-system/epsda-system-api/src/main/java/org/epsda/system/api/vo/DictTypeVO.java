package org.epsda.system.api.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Created with IntelliJ IDEA.
 * Description: 字典类型视图对象
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:22
 * Package Name: org.epsda.system.api.vo
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "字典类型信息")
public class DictTypeVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "字典类型 ID")
    private Long id;

    @Schema(description = "字典唯一编码")
    private String dictCode;

    @Schema(description = "字典名称")
    private String dictName;

    @Schema(description = "状态（0 禁用，1 正常）")
    private Integer status;

    @Schema(description = "是否系统内置（true 表示受保护，不允许禁用或删除）")
    private Boolean builtin;

    @Schema(description = "排序号")
    private Integer sort;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
