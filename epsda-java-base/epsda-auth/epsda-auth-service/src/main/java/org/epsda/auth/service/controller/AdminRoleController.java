package org.epsda.auth.service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.constants.AuthApiPaths;
import org.epsda.auth.api.constants.AuthPermissionCodes;
import org.epsda.auth.api.dto.AssignPermissionsRequest;
import org.epsda.auth.api.dto.RoleSaveRequest;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.vo.RoleVO;
import org.epsda.auth.service.service.RoleManageService;
import org.epsda.common.domain.response.ResultWrapper;
import org.epsda.common.idempotent.annotation.Idempotent;
import org.epsda.common.operlog.annotation.OperLog;
import org.epsda.common.operlog.enums.OperType;
import org.epsda.common.security.annotation.SaAdminCheckPermission;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: RBAC 角色管理接口
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:16
 * Package Name: org.epsda.auth.service.controller
 * Project Name: epsda-java-base
 */
@Tag(name = "角色管理", description = "RBAC 角色查询、新增、编辑、虚拟删除与权限分配")
@RestController
@RequestMapping(AuthApiPaths.ADMIN_ROLES_BASE)
@RequiredArgsConstructor
public class AdminRoleController {

    private static final String OPER_LOG_MODULE = "角色管理";

    private final RoleManageService roleManageService;

    @Operation(summary = "查询角色列表")
    @SaAdminCheckPermission(AuthPermissionCodes.ROLE_LIST)
    @GetMapping("/list")
    public ResultWrapper<List<RoleVO>> list(@RequestParam(required = false) AccountType accountType) {
        return ResultWrapper.success(roleManageService.listRoles(accountType));
    }

    @Operation(summary = "新增角色")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.CREATE)
    @SaAdminCheckPermission(AuthPermissionCodes.ROLE_CREATE)
    @PostMapping("/create")
    public ResultWrapper<String> create(@Valid @RequestBody RoleSaveRequest request) {
        return ResultWrapper.success(String.valueOf(roleManageService.createRole(request)));
    }

    @Operation(summary = "编辑角色")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.UPDATE)
    @SaAdminCheckPermission(AuthPermissionCodes.ROLE_UPDATE)
    @PutMapping("/{id}")
    public ResultWrapper<Void> update(@PathVariable Long id, @Valid @RequestBody RoleSaveRequest request) {
        roleManageService.updateRole(id, request);
        return ResultWrapper.success();
    }

    @Operation(summary = "虚拟删除角色")
    @Idempotent(key = "#id")
    @OperLog(module = OPER_LOG_MODULE, type = OperType.DELETE)
    @SaAdminCheckPermission(AuthPermissionCodes.ROLE_DELETE)
    @DeleteMapping("/{id}")
    public ResultWrapper<Void> delete(@PathVariable Long id) {
        roleManageService.deleteRole(id);
        return ResultWrapper.success();
    }

    @Operation(summary = "为角色分配权限资源")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.GRANT)
    @SaAdminCheckPermission(AuthPermissionCodes.ROLE_PERM)
    @PutMapping("/{id}/permissions")
    public ResultWrapper<Void> assignPermissions(@PathVariable Long id,
                                                @Valid @RequestBody AssignPermissionsRequest request) {
        roleManageService.assignPermissions(id, request);
        return ResultWrapper.success();
    }
}
