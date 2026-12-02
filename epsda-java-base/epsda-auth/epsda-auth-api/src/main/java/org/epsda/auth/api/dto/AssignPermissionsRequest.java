package org.epsda.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 角色分配权限请求参数
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:58
 * Package Name: org.epsda.auth.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "角色分配权限请求")
public class AssignPermissionsRequest {

    @NotNull(message = "权限 ID 列表不能为空")
    @Schema(description = "目标权限 ID 集合（全量覆盖）", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> permissionIds;
}
