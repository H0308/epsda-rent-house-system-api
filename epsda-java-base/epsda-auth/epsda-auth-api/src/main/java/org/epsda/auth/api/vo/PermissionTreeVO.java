package org.epsda.auth.api.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 权限与菜单树节点视图对象
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:00
 * Package Name: org.epsda.auth.api.vo
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "权限菜单树节点")
public class PermissionTreeVO {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "权限 ID")
    private Long id;

    @Schema(description = "所属账号体系（admin / user）")
    private String accountType;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "父级权限 ID")
    private Long parentId;

    @Schema(description = "权限类型（1 目录，2 菜单，3 按钮或接口）")
    private Integer permType;

    @Schema(description = "权限或菜单名称")
    private String permName;

    @Schema(description = "权限标识编码")
    private String permCode;

    @Schema(description = "前端路由路径")
    private String routePath;

    @Schema(description = "前端组件路径")
    private String component;

    @Schema(description = "图标名称")
    private String icon;

    @Schema(description = "排序号")
    private Integer sort;

    @Schema(description = "状态（0 禁用，1 正常）")
    private Integer status;

    @Schema(description = "子节点列表")
    private List<PermissionTreeVO> children = new ArrayList<>();
}
