package org.epsda.system.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * Created with IntelliJ IDEA.
 * Description: 面向业务消费与跨服务调用的轻量启用字典选项视图对象
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:22
 * Package Name: org.epsda.system.api.vo
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "启用状态字典选项")
public class DictOptionVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "展示标签文案")
    private String label;

    @Schema(description = "业务存储值")
    private String value;

    @Schema(description = "前端展示标签语义（primary/success/info/warning/danger，空串为默认）")
    private String tagType;

    @Schema(description = "是否为默认选项")
    private Boolean defaultItem;

    @Schema(description = "排序号")
    private Integer sort;
}
