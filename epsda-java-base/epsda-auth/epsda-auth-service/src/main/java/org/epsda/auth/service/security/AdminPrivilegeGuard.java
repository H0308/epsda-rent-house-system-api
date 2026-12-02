package org.epsda.auth.service.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.enums.EnableStatus;
import org.epsda.auth.service.entity.AuthPermission;
import org.epsda.auth.service.entity.AuthRole;
import org.epsda.auth.service.mapper.AuthPermissionMapper;
import org.epsda.auth.service.mapper.AuthRoleMapper;
import org.epsda.common.bizexception.exception.AuthException;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.mybatisplus.constants.MybatisPlusConstants;
import org.epsda.common.security.core.StpKit;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Created with IntelliJ IDEA.
 * Description: 管理端垂直越权（防间接提权）领域守卫组件，基于实时数据库权限集合子集原则校验操作边界
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 20:43
 * Package Name: org.epsda.auth.service.security
 * Project Name: epsda-java-base
 */
@Component
@RequiredArgsConstructor
public class AdminPrivilegeGuard {

    private final AuthRoleMapper authRoleMapper;
    private final AuthPermissionMapper authPermissionMapper;

    /**
     * 校验当前操作人是否有权操作目标管理员账号（编辑、改密、启停、删除、改角色）。
     * 非超管不得操作超管账号，也不得操作拥有超出自身权限集合的管理员账号。
     *
     * @param targetAdminId 目标管理员 ID
     */
    public void assertCanOperateAdmin(Long targetAdminId) {
        Long operatorId = StpKit.ADMIN.getLoginIdAsLong();
        List<AuthRole> operatorRoles = loadAdminEnabledRoles(operatorId);
        if (isSuperAdmin(operatorRoles)) {
            return;
        }

        List<AuthRole> targetRoles = loadAdminEnabledRoles(targetAdminId);
        if (isSuperAdmin(targetRoles)) {
            throw new AuthException(ResultCode.AUTH_PRIVILEGE_ESCALATION_FORBIDDEN);
        }

        Set<String> targetPerms = loadPermCodesByRoles(targetRoles);
        if (targetPerms.isEmpty()) {
            return;
        }
        Set<String> operatorPerms = loadPermCodesByRoles(operatorRoles);
        if (!operatorPerms.containsAll(targetPerms)) {
            throw new AuthException(ResultCode.AUTH_PRIVILEGE_ESCALATION_FORBIDDEN);
        }
    }

    /**
     * 校验当前操作人是否有权为目标管理员分配指定角色集合。
     * 禁止修改当前登录人自身角色；非超管禁止分配 SUPER_ADMIN 角色或包含超出自身权限的角色。
     *
     * @param targetAdminId 目标管理员 ID（创建新管理员时传 {@code null}）
     * @param targetRoleIds 目标角色 ID 集合
     */
    public void assertCanAssignAdminRoles(Long targetAdminId, Collection<Long> targetRoleIds) {
        Long operatorId = StpKit.ADMIN.getLoginIdAsLong();
        if (targetAdminId != null) {
            if (operatorId.equals(targetAdminId)) {
                throw new AuthException(ResultCode.AUTH_SELF_OPERATION_FORBIDDEN);
            }
            assertCanOperateAdmin(targetAdminId);
        }

        List<AuthRole> operatorRoles = loadAdminEnabledRoles(operatorId);
        if (isSuperAdmin(operatorRoles)) {
            return;
        }

        if (targetRoleIds == null || targetRoleIds.isEmpty()) {
            return;
        }

        List<AuthRole> targetRoles = authRoleMapper.selectList(
                new LambdaQueryWrapper<AuthRole>()
                        .select(AuthRole::getId, AuthRole::getRoleCode)
                        .eq(AuthRole::getAccountType, AccountType.ADMIN.getCode())
                        .in(AuthRole::getId, targetRoleIds)
        );
        if (isSuperAdmin(targetRoles)) {
            throw new AuthException(ResultCode.AUTH_PRIVILEGE_ESCALATION_FORBIDDEN);
        }

        Set<String> requiredPerms = loadPermCodesByRoleIds(targetRoleIds);
        if (requiredPerms.isEmpty()) {
            return;
        }
        Set<String> operatorPerms = loadPermCodesByRoles(operatorRoles);
        if (!operatorPerms.containsAll(requiredPerms)) {
            throw new AuthException(ResultCode.AUTH_PRIVILEGE_ESCALATION_FORBIDDEN);
        }
    }

    /**
     * 校验当前操作人是否有权编辑、删除或授权目标角色（仅约束管理端 admin 体系角色）。
     *
     * @param targetRole 目标角色实体
     */
    public void assertCanManageRole(AuthRole targetRole) {
        if (!AccountType.ADMIN.getCode().equals(targetRole.getAccountType())) {
            return;
        }
        Long operatorId = StpKit.ADMIN.getLoginIdAsLong();
        List<AuthRole> operatorRoles = loadAdminEnabledRoles(operatorId);
        if (isSuperAdmin(operatorRoles)) {
            return;
        }

        if (AuthConstants.SUPER_ADMIN_ROLE_CODE.equals(targetRole.getRoleCode())) {
            throw new AuthException(ResultCode.AUTH_PRIVILEGE_ESCALATION_FORBIDDEN);
        }

        Set<String> rolePerms = loadPermCodesByRoleIds(List.of(targetRole.getId()));
        if (rolePerms.isEmpty()) {
            return;
        }
        Set<String> operatorPerms = loadPermCodesByRoles(operatorRoles);
        if (!operatorPerms.containsAll(rolePerms)) {
            throw new AuthException(ResultCode.AUTH_PRIVILEGE_ESCALATION_FORBIDDEN);
        }
    }

    /**
     * 校验当前操作人是否有权为目标角色分配指定权限集合（仅约束管理端 admin 体系角色）。
     *
     * @param targetRole    目标角色实体
     * @param targetPermIds 待分配的权限 ID 集合
     */
    public void assertCanAssignRolePermissions(AuthRole targetRole, Collection<Long> targetPermIds) {
        if (!AccountType.ADMIN.getCode().equals(targetRole.getAccountType())) {
            return;
        }
        assertCanManageRole(targetRole);

        Long operatorId = StpKit.ADMIN.getLoginIdAsLong();
        List<AuthRole> operatorRoles = loadAdminEnabledRoles(operatorId);
        if (isSuperAdmin(operatorRoles)) {
            return;
        }

        if (targetPermIds == null || targetPermIds.isEmpty()) {
            return;
        }

        List<AuthPermission> targetPermissions = authPermissionMapper.selectList(
                new LambdaQueryWrapper<AuthPermission>()
                        .select(AuthPermission::getPermCode)
                        .eq(AuthPermission::getAccountType, AccountType.ADMIN.getCode())
                        .in(AuthPermission::getId, targetPermIds)
        );
        Set<String> operatorPerms = loadPermCodesByRoles(operatorRoles);
        for (AuthPermission permission : targetPermissions) {
            String permCode = permission.getPermCode();
            if (containsWildcard(permCode) || !operatorPerms.contains(permCode)) {
                throw new AuthException(ResultCode.AUTH_PRIVILEGE_ESCALATION_FORBIDDEN);
            }
        }
    }

    /**
     * 校验新增或编辑的权限标识是否越权（非超管禁止写入包含通配符 {@code *} 的权限标识）。
     *
     * @param permCode 权限标识编码
     */
    public void assertCanSavePermissionCode(String permCode) {
        if (!containsWildcard(permCode)) {
            return;
        }
        Long operatorId = StpKit.ADMIN.getLoginIdAsLong();
        if (!isSuperAdmin(loadAdminEnabledRoles(operatorId))) {
            throw new AuthException(ResultCode.AUTH_PRIVILEGE_ESCALATION_FORBIDDEN);
        }
    }

    /**
     * 校验当前操作人是否有权修改或删除已有权限节点（非超管不得篡改自身未拥有的管理端权限节点）。
     *
     * @param targetPermission 目标权限实体
     */
    public void assertCanManagePermission(AuthPermission targetPermission) {
        if (!AccountType.ADMIN.getCode().equals(targetPermission.getAccountType())) {
            return;
        }
        Long operatorId = StpKit.ADMIN.getLoginIdAsLong();
        List<AuthRole> operatorRoles = loadAdminEnabledRoles(operatorId);
        if (isSuperAdmin(operatorRoles)) {
            return;
        }

        String permCode = targetPermission.getPermCode();
        Set<String> operatorPerms = loadPermCodesByRoles(operatorRoles);
        if (containsWildcard(permCode) || !operatorPerms.contains(permCode)) {
            throw new AuthException(ResultCode.AUTH_PRIVILEGE_ESCALATION_FORBIDDEN);
        }
    }

    private List<AuthRole> loadAdminEnabledRoles(Long adminId) {
        return authRoleMapper.selectEnabledRolesByAccount(
                AccountType.ADMIN.getCode(),
                adminId,
                EnableStatus.ENABLED.getCode(),
                MybatisPlusConstants.NOT_DELETED
        );
    }

    private boolean isSuperAdmin(Collection<AuthRole> roles) {
        if (roles == null || roles.isEmpty()) {
            return false;
        }
        return roles.stream().anyMatch(role -> AuthConstants.SUPER_ADMIN_ROLE_CODE.equals(role.getRoleCode()));
    }

    private Set<String> loadPermCodesByRoles(Collection<AuthRole> roles) {
        if (roles == null || roles.isEmpty()) {
            return Collections.emptySet();
        }
        List<Long> roleIds = roles.stream().map(AuthRole::getId).toList();
        return loadPermCodesByRoleIds(roleIds);
    }

    private Set<String> loadPermCodesByRoleIds(Collection<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return Collections.emptySet();
        }
        List<AuthPermission> permissions = authPermissionMapper.selectEnabledPermissionsByRoleIds(
                roleIds,
                AccountType.ADMIN.getCode(),
                EnableStatus.ENABLED.getCode(),
                MybatisPlusConstants.NOT_DELETED
        );
        return permissions.stream()
                .map(AuthPermission::getPermCode)
                .collect(Collectors.toCollection(HashSet::new));
    }

    private boolean containsWildcard(String permCode) {
        return permCode != null && permCode.contains(AuthConstants.PERMISSION_WILDCARD);
    }
}
