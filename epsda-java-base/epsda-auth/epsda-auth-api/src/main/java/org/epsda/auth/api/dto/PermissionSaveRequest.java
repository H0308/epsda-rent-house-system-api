package org.epsda.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.enums.EnableStatus;
import org.epsda.auth.api.enums.PermissionType;

/**
 * Created with IntelliJ IDEA.
 * Description: 新增或编辑权限资源请求参数
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:58
 * Package Name: org.epsda.auth.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "权限资源保存请求")
public class PermissionSaveRequest {

    @NotNull(message = "所属账号体系不能为空")
    @Schema(description = "所属账号体系（ADMIN 管理员，USER 普通用户）", requiredMode = Schema.RequiredMode.REQUIRED)
    private AccountType accountType;

    @Schema(description = "父级权限 ID，顶级节点传 0")
    private Long parentId;

    @NotNull(message = "权限类型不能为空")
    @Schema(description = "权限类型（DIRECTORY 目录，MENU 菜单，BUTTON 按钮或接口）", requiredMode = Schema.RequiredMode.REQUIRED)
    private PermissionType permType;

    @NotBlank(message = "权限名称不能为空")
    @Size(max = AuthConstants.ROLE_FIELD_MAX_LENGTH, message = "权限名称长度超出限制")
    @Schema(description = "权限或菜单名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String permName;

    @NotBlank(message = "权限标识不能为空")
    @Size(max = AuthConstants.PERMISSION_CODE_MAX_LENGTH, message = "权限标识长度超出限制")
    @Schema(description = "权限标识编码（如 auth:admin:list）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String permCode;

    @Size(max = AuthConstants.REMARK_MAX_LENGTH, message = "路由地址长度超出限制")
    @Schema(description = "前端路由路径")
    private String routePath;

    @Size(max = AuthConstants.REMARK_MAX_LENGTH, message = "组件路径长度超出限制")
    @Schema(description = "前端组件路径")
    private String component;

    @Size(max = AuthConstants.ROLE_FIELD_MAX_LENGTH, message = "图标名称长度超出限制")
    @Schema(description = "图标名称")
    private String icon;

    @Schema(description = "排序号，越小越靠前")
    private Integer sort;

    @Schema(description = "状态，默认 ENABLED")
    private EnableStatus status;
}
