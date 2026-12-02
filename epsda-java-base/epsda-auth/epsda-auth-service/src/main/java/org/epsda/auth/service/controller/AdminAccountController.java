package org.epsda.auth.service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.constants.AuthApiPaths;
import org.epsda.auth.api.constants.AuthPermissionCodes;
import org.epsda.auth.api.dto.AdminCreateRequest;
import org.epsda.auth.api.dto.AdminUpdateRequest;
import org.epsda.auth.api.dto.AssignRolesRequest;
import org.epsda.auth.api.dto.PageQueryRequest;
import org.epsda.auth.api.dto.StatusUpdateRequest;
import org.epsda.auth.api.vo.AdminAccountVO;
import org.epsda.auth.service.service.AdminManageService;
import org.epsda.common.domain.response.PageResult;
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
import org.springframework.web.bind.annotation.RestController;

/**
 * Created with IntelliJ IDEA.
 * Description: 后台管理员账号管理接口
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:16
 * Package Name: org.epsda.auth.service.controller
 * Project Name: epsda-java-base
 */
@Tag(name = "管理员账号管理", description = "后台管理员分页查询、维护、启停与角色分配")
@RestController
@RequestMapping(AuthApiPaths.ADMIN_ACCOUNTS_BASE)
@RequiredArgsConstructor
public class AdminAccountController {

    private static final String OPER_LOG_MODULE = "管理员账号管理";

    private final AdminManageService adminManageService;

    @Operation(summary = "分页查询管理员列表")
    @SaAdminCheckPermission(AuthPermissionCodes.ADMIN_LIST)
    @GetMapping("/page")
    public ResultWrapper<PageResult<AdminAccountVO>> page(@Valid PageQueryRequest query) {
        return ResultWrapper.success(adminManageService.pageAdmins(query));
    }

    @Operation(summary = "创建管理员账号")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.CREATE)
    @SaAdminCheckPermission(AuthPermissionCodes.ADMIN_CREATE)
    @PostMapping("/create")
    public ResultWrapper<String> create(@Valid @RequestBody AdminCreateRequest request) {
        return ResultWrapper.success(String.valueOf(adminManageService.createAdmin(request)));
    }

    @Operation(summary = "更新管理员资料（昵称）")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.UPDATE)
    @SaAdminCheckPermission(AuthPermissionCodes.ADMIN_UPDATE)
    @PutMapping("/{id}")
    public ResultWrapper<Void> update(@PathVariable Long id, @Valid @RequestBody AdminUpdateRequest request) {
        adminManageService.updateAdmin(id, request);
        return ResultWrapper.success();
    }

    @Operation(summary = "重置管理员头像为默认头像")
    @Idempotent(key = "#id")
    @OperLog(module = OPER_LOG_MODULE, type = OperType.UPDATE)
    @SaAdminCheckPermission(AuthPermissionCodes.ADMIN_UPDATE)
    @PutMapping("/{id}/avatar/reset")
    public ResultWrapper<String> resetAvatar(@PathVariable Long id) {
        return ResultWrapper.success(adminManageService.resetAdminAvatar(id));
    }

    @Operation(summary = "重置管理员密码（生成随机密码并发送至其邮箱，同时强制下线）")
    @OperLog(module = OPER_LOG_MODULE, type = OperType.UPDATE)
    @SaAdminCheckPermission(AuthPermissionCodes.ADMIN_RESET_PASSWORD)
    @PutMapping("/{id}/password/reset")
    public ResultWrapper<Void> resetPassword(@PathVariable Long id) {
        adminManageService.resetAdminPassword(id);
        return ResultWrapper.success();
    }

    @Operation(summary = "启用或禁用管理员账号（禁用时自动强制下线）")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.STATUS)
    @SaAdminCheckPermission(AuthPermissionCodes.ADMIN_STATUS)
    @PutMapping("/{id}/status")
    public ResultWrapper<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        adminManageService.updateAdminStatus(id, request);
        return ResultWrapper.success();
    }

    @Operation(summary = "虚拟删除管理员账号")
    @Idempotent(key = "#id")
    @OperLog(module = OPER_LOG_MODULE, type = OperType.DELETE)
    @SaAdminCheckPermission(AuthPermissionCodes.ADMIN_DELETE)
    @DeleteMapping("/{id}")
    public ResultWrapper<Void> delete(@PathVariable Long id) {
        adminManageService.deleteAdmin(id);
        return ResultWrapper.success();
    }

    @Operation(summary = "为管理员分配角色")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.GRANT)
    @SaAdminCheckPermission(AuthPermissionCodes.ADMIN_ROLE)
    @PutMapping("/{id}/roles")
    public ResultWrapper<Void> assignRoles(@PathVariable Long id, @Valid @RequestBody AssignRolesRequest request) {
        adminManageService.assignRoles(id, request);
        return ResultWrapper.success();
    }
}
