package org.epsda.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.enums.EnableStatus;

/**
 * Created with IntelliJ IDEA.
 * Description: 新增或编辑角色请求参数
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:58
 * Package Name: org.epsda.auth.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "角色保存请求")
public class RoleSaveRequest {

    @NotNull(message = "所属账号体系不能为空")
    @Schema(description = "所属账号体系（ADMIN 管理员，USER 普通用户）", requiredMode = Schema.RequiredMode.REQUIRED)
    private AccountType accountType;

    @NotBlank(message = "角色编码不能为空")
    @Size(max = AuthConstants.ROLE_FIELD_MAX_LENGTH, message = "角色编码长度超出限制")
    @Schema(description = "角色编码", requiredMode = Schema.RequiredMode.REQUIRED, example = "OPERATOR")
    private String roleCode;

    @NotBlank(message = "角色名称不能为空")
    @Size(max = AuthConstants.ROLE_FIELD_MAX_LENGTH, message = "角色名称长度超出限制")
    @Schema(description = "角色名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "运营管理员")
    private String roleName;

    @Schema(description = "角色状态，默认 ENABLED")
    private EnableStatus status;

    @Schema(description = "排序号，越小越靠前")
    private Integer sort;

    @Size(max = AuthConstants.REMARK_MAX_LENGTH, message = "备注长度超出限制")
    @Schema(description = "备注说明")
    private String remark;
}
