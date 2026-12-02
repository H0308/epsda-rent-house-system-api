package org.epsda.auth.service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.constants.AuthApiPaths;
import org.epsda.auth.api.constants.AuthPermissionCodes;
import org.epsda.auth.api.dto.PermissionSaveRequest;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.vo.PermissionTreeVO;
import org.epsda.auth.service.service.PermissionManageService;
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
 * Description: RBAC 权限与菜单资源管理接口
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:16
 * Package Name: org.epsda.auth.service.controller
 * Project Name: epsda-java-base
 */
@Tag(name = "权限与菜单管理", description = "RBAC 权限菜单树查询、新增、编辑与虚拟删除")
@RestController
@RequestMapping(AuthApiPaths.ADMIN_PERMISSIONS_BASE)
@RequiredArgsConstructor
public class AdminPermissionController {

    private static final String OPER_LOG_MODULE = "权限与菜单管理";

    private final PermissionManageService permissionManageService;

    @Operation(summary = "查询权限与菜单树")
    @SaAdminCheckPermission(AuthPermissionCodes.PERM_LIST)
    @GetMapping("/tree")
    public ResultWrapper<List<PermissionTreeVO>> tree(@RequestParam(required = false) AccountType accountType) {
        return ResultWrapper.success(permissionManageService.listPermissionTree(accountType));
    }

    @Operation(summary = "新增权限或菜单节点")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.CREATE)
    @SaAdminCheckPermission(AuthPermissionCodes.PERM_CREATE)
    @PostMapping("/create")
    public ResultWrapper<String> create(@Valid @RequestBody PermissionSaveRequest request) {
        return ResultWrapper.success(String.valueOf(permissionManageService.createPermission(request)));
    }

    @Operation(summary = "编辑权限或菜单节点")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.UPDATE)
    @SaAdminCheckPermission(AuthPermissionCodes.PERM_UPDATE)
    @PutMapping("/{id}")
    public ResultWrapper<Void> update(@PathVariable Long id, @Valid @RequestBody PermissionSaveRequest request) {
        permissionManageService.updatePermission(id, request);
        return ResultWrapper.success();
    }

    @Operation(summary = "虚拟删除权限或菜单节点")
    @Idempotent(key = "#id")
    @OperLog(module = OPER_LOG_MODULE, type = OperType.DELETE)
    @SaAdminCheckPermission(AuthPermissionCodes.PERM_DELETE)
    @DeleteMapping("/{id}")
    public ResultWrapper<Void> delete(@PathVariable Long id) {
        permissionManageService.deletePermission(id);
        return ResultWrapper.success();
    }
}
