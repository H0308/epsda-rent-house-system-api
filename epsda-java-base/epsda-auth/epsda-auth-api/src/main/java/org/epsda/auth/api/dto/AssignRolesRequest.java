package org.epsda.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 账号分配角色请求参数
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:58
 * Package Name: org.epsda.auth.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "账号分配角色请求")
public class AssignRolesRequest {

    @NotNull(message = "角色 ID 列表不能为空")
    @Schema(description = "目标角色 ID 集合（全量覆盖）", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> roleIds;
}
