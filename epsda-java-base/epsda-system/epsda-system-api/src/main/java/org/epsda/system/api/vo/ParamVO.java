package org.epsda.system.api.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统参数视图对象
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 10:00
 * Package Name: org.epsda.system.api.vo
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "系统参数信息")
public class ParamVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "系统参数 ID")
    private Long id;

    @Schema(description = "参数键")
    private String paramKey;

    @Schema(description = "参数名称")
    private String paramName;

    @Schema(description = "参数值")
    private String paramValue;

    @Schema(description = "参数值类型（STRING、NUMBER、BOOLEAN、JSON）")
    private String valueType;

    @Schema(description = "是否系统内置（true 表示受保护，不允许删除）")
    private Boolean builtin;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
