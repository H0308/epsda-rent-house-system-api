package org.epsda.auth.service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.constants.AuthApiPaths;
import org.epsda.auth.api.constants.AuthPermissionCodes;
import org.epsda.auth.api.dto.AssignRolesRequest;
import org.epsda.auth.api.dto.PageQueryRequest;
import org.epsda.auth.api.dto.StatusUpdateRequest;
import org.epsda.auth.api.vo.UserAccountVO;
import org.epsda.auth.service.service.UserManageService;
import org.epsda.common.domain.response.PageResult;
import org.epsda.common.domain.response.ResultWrapper;
import org.epsda.common.idempotent.annotation.Idempotent;
import org.epsda.common.operlog.annotation.OperLog;
import org.epsda.common.operlog.enums.OperType;
import org.epsda.common.security.annotation.SaAdminCheckPermission;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created with IntelliJ IDEA.
 * Description: 后台普通用户管理接口
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:16
 * Package Name: org.epsda.auth.service.controller
 * Project Name: epsda-java-base
 */
@Tag(name = "普通用户管理", description = "后台管理端对普通用户的分页查询、启停、虚拟删除与角色分配")
@RestController
@RequestMapping(AuthApiPaths.ADMIN_USERS_BASE)
@RequiredArgsConstructor
public class AdminUserController {

    private static final String OPER_LOG_MODULE = "普通用户管理";

    private final UserManageService userManageService;

    @Operation(summary = "分页查询普通用户列表")
    @SaAdminCheckPermission(AuthPermissionCodes.USER_LIST)
    @GetMapping("/page")
    public ResultWrapper<PageResult<UserAccountVO>> page(@Valid PageQueryRequest query) {
        return ResultWrapper.success(userManageService.pageUsers(query));
    }

    @Operation(summary = "启用或禁用普通用户（禁用时自动强制下线）")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.STATUS)
    @SaAdminCheckPermission(AuthPermissionCodes.USER_STATUS)
    @PutMapping("/{id}/status")
    public ResultWrapper<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        userManageService.updateUserStatus(id, request);
        return ResultWrapper.success();
    }

    @Operation(summary = "虚拟删除普通用户账号")
    @Idempotent(key = "#id")
    @OperLog(module = OPER_LOG_MODULE, type = OperType.DELETE)
    @SaAdminCheckPermission(AuthPermissionCodes.USER_DELETE)
    @DeleteMapping("/{id}")
    public ResultWrapper<Void> delete(@PathVariable Long id) {
        userManageService.deleteUser(id);
        return ResultWrapper.success();
    }

    @Operation(summary = "为普通用户分配角色")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.GRANT)
    @SaAdminCheckPermission(AuthPermissionCodes.USER_ROLE)
    @PutMapping("/{id}/roles")
    public ResultWrapper<Void> assignRoles(@PathVariable Long id, @Valid @RequestBody AssignRolesRequest request) {
        userManageService.assignRoles(id, request);
        return ResultWrapper.success();
    }

    @Operation(summary = "重置普通用户头像为默认头像")
    @Idempotent(key = "#id")
    @OperLog(module = OPER_LOG_MODULE, type = OperType.UPDATE)
    @SaAdminCheckPermission(AuthPermissionCodes.USER_UPDATE)
    @PutMapping("/{id}/avatar/reset")
    public ResultWrapper<String> resetAvatar(@PathVariable Long id) {
        return ResultWrapper.success(userManageService.resetUserAvatar(id));
    }

    @Operation(summary = "重置普通用户密码（生成随机密码并发送至其邮箱，同时强制下线）")
    @OperLog(module = OPER_LOG_MODULE, type = OperType.UPDATE)
    @SaAdminCheckPermission(AuthPermissionCodes.USER_RESET_PASSWORD)
    @PutMapping("/{id}/password/reset")
    public ResultWrapper<Void> resetPassword(@PathVariable Long id) {
        userManageService.resetUserPassword(id);
        return ResultWrapper.success();
    }
}
