package org.epsda.auth.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.api.dto.AssignPermissionsRequest;
import org.epsda.auth.api.dto.RoleSaveRequest;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.enums.EnableStatus;
import org.epsda.auth.api.vo.RoleVO;
import org.epsda.auth.service.converter.AuthConverter;
import org.epsda.auth.service.entity.AuthAccountRole;
import org.epsda.auth.service.entity.AuthPermission;
import org.epsda.auth.service.entity.AuthRole;
import org.epsda.auth.service.entity.AuthRolePermission;
import org.epsda.auth.service.mapper.AuthAccountRoleMapper;
import org.epsda.auth.service.mapper.AuthPermissionMapper;
import org.epsda.auth.service.mapper.AuthRoleMapper;
import org.epsda.auth.service.mapper.AuthRolePermissionMapper;
import org.epsda.auth.service.security.AdminPrivilegeGuard;
import org.epsda.auth.service.service.AuthPermissionCacheService;
import org.epsda.auth.service.service.RoleManageService;
import org.epsda.common.bizexception.exception.AuthException;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.mybatisplus.constants.MybatisPlusConstants;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Created with IntelliJ IDEA.
 * Description: RBAC 角色管理与授权服务实现
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:40
 * Package Name: org.epsda.auth.service.service.impl
 * Project Name: epsda-java-base
 */
@Service
@RequiredArgsConstructor
public class RoleManageServiceImpl implements RoleManageService {

    private final AuthRoleMapper authRoleMapper;
    private final AuthPermissionMapper authPermissionMapper;
    private final AuthAccountRoleMapper authAccountRoleMapper;
    private final AuthRolePermissionMapper authRolePermissionMapper;
    private final AuthPermissionCacheService permissionCacheService;
    private final AuthConverter authConverter;
    private final AdminPrivilegeGuard adminPrivilegeGuard;

    @Override
    public List<RoleVO> listRoles(AccountType accountType) {
        LambdaQueryWrapper<AuthRole> wrapper = new LambdaQueryWrapper<AuthRole>()
                .orderByAsc(AuthRole::getSort, AuthRole::getId);
        if (accountType != null) {
            wrapper.eq(AuthRole::getAccountType, accountType.getCode());
        }
        List<AuthRole> roles = authRoleMapper.selectList(wrapper);
        if (roles.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> roleIds = roles.stream().map(AuthRole::getId).toList();
        List<AuthRolePermission> rolePerms = authRolePermissionMapper.selectList(
                new LambdaQueryWrapper<AuthRolePermission>()
                        .select(AuthRolePermission::getRoleId, AuthRolePermission::getPermissionId)
                        .in(AuthRolePermission::getRoleId, roleIds)
        );
        Map<Long, List<String>> permMap = rolePerms.stream().collect(Collectors.groupingBy(
                AuthRolePermission::getRoleId,
                Collectors.mapping(item -> String.valueOf(item.getPermissionId()), Collectors.toList())
        ));

        return roles.stream()
                .map(role -> {
                    RoleVO vo = authConverter.toRoleVO(role);
                    vo.setPermissionIds(permMap.getOrDefault(role.getId(), Collections.emptyList()));
                    return vo;
                })
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRole(RoleSaveRequest request) {
        String accountType = request.getAccountType().getCode();
        String roleCode = request.getRoleCode().trim();

        Long count = authRoleMapper.selectCount(
                new LambdaQueryWrapper<AuthRole>()
                        .eq(AuthRole::getAccountType, accountType)
                        .eq(AuthRole::getRoleCode, roleCode)
        );
        if (count != null && count > 0L) {
            throw new AuthException(ResultCode.AUTH_ROLE_CODE_ALREADY_EXISTS);
        }

        AuthRole role = new AuthRole();
        role.setAccountType(accountType);
        role.setRoleCode(roleCode);
        role.setRoleName(request.getRoleName().trim());
        role.setStatus(request.getStatus() == null ? EnableStatus.ENABLED.getCode() : request.getStatus().getCode());
        role.setSort(request.getSort() == null ? AuthConstants.DEFAULT_SORT : request.getSort());
        role.setRemark(request.getRemark() == null ? "" : request.getRemark().trim());

        try {
            authRoleMapper.insert(role);
        } catch (DuplicateKeyException ex) {
            throw new AuthException(ResultCode.AUTH_ROLE_CODE_ALREADY_EXISTS);
        }
        return role.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(Long roleId, RoleSaveRequest request) {
        AuthRole existing = requireRole(roleId);
        adminPrivilegeGuard.assertCanManageRole(existing);
        String newRoleCode = request.getRoleCode().trim();
        Integer newStatus = request.getStatus() == null ? existing.getStatus() : request.getStatus().getCode();

        if (isBuiltinRole(existing)) {
            if (!existing.getRoleCode().equals(newRoleCode)
                    || !existing.getAccountType().equals(request.getAccountType().getCode())
                    || !Integer.valueOf(EnableStatus.ENABLED.getCode()).equals(newStatus)) {
                throw new AuthException(ResultCode.AUTH_BUILTIN_ROLE_PROTECTED);
            }
        }

        Long duplicateCount = authRoleMapper.selectCount(
                new LambdaQueryWrapper<AuthRole>()
                        .eq(AuthRole::getAccountType, request.getAccountType().getCode())
                        .eq(AuthRole::getRoleCode, newRoleCode)
                        .ne(AuthRole::getId, roleId)
        );
        if (duplicateCount != null && duplicateCount > 0L) {
            throw new AuthException(ResultCode.AUTH_ROLE_CODE_ALREADY_EXISTS);
        }

        AuthRole updateEntity = new AuthRole();
        updateEntity.setAccountType(request.getAccountType().getCode());
        updateEntity.setRoleCode(newRoleCode);
        updateEntity.setRoleName(request.getRoleName().trim());
        updateEntity.setStatus(newStatus);
        updateEntity.setSort(request.getSort() == null ? existing.getSort() : request.getSort());
        updateEntity.setRemark(request.getRemark() == null ? existing.getRemark() : request.getRemark().trim());
        authRoleMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<AuthRole>().eq(AuthRole::getId, roleId)
        );

        permissionCacheService.evictByRoleId(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long roleId) {
        AuthRole existing = requireRole(roleId);
        if (isBuiltinRole(existing)) {
            throw new AuthException(ResultCode.AUTH_BUILTIN_ROLE_PROTECTED);
        }
        adminPrivilegeGuard.assertCanManageRole(existing);

        permissionCacheService.evictByRoleId(roleId);
        authRoleMapper.deleteById(existing);

        authAccountRoleMapper.update(
                new AuthAccountRole(),
                new LambdaUpdateWrapper<AuthAccountRole>()
                        .eq(AuthAccountRole::getRoleId, roleId)
                        .setSql(MybatisPlusConstants.LOGIC_DELETE_SET_SQL)
        );

        authRolePermissionMapper.update(
                new AuthRolePermission(),
                new LambdaUpdateWrapper<AuthRolePermission>()
                        .eq(AuthRolePermission::getRoleId, roleId)
                        .setSql(MybatisPlusConstants.LOGIC_DELETE_SET_SQL)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(Long roleId, AssignPermissionsRequest request) {
        AuthRole existing = requireRole(roleId);
        Set<Long> uniquePermIds = request.getPermissionIds() == null
                ? Collections.emptySet()
                : new LinkedHashSet<>(request.getPermissionIds());
        adminPrivilegeGuard.assertCanAssignRolePermissions(existing, uniquePermIds);

        if (!uniquePermIds.isEmpty()) {
            List<AuthPermission> permissions = authPermissionMapper.selectList(
                    new LambdaQueryWrapper<AuthPermission>()
                            .select(AuthPermission::getId)
                            .eq(AuthPermission::getAccountType, existing.getAccountType())
                            .in(AuthPermission::getId, uniquePermIds)
            );
            if (permissions.size() != uniquePermIds.size()) {
                throw new AuthException(ResultCode.AUTH_PERMISSION_NOT_FOUND);
            }
        }

        authRolePermissionMapper.update(
                new AuthRolePermission(),
                new LambdaUpdateWrapper<AuthRolePermission>()
                        .eq(AuthRolePermission::getRoleId, roleId)
                        .setSql(MybatisPlusConstants.LOGIC_DELETE_SET_SQL)
        );

        if (!uniquePermIds.isEmpty()) {
            List<AuthRolePermission> newBindings = uniquePermIds.stream()
                    .map(permId -> {
                        AuthRolePermission binding = new AuthRolePermission();
                        binding.setRoleId(roleId);
                        binding.setPermissionId(permId);
                        return binding;
                    })
                    .toList();
            authRolePermissionMapper.insert(newBindings);
        }

        permissionCacheService.evictByRoleId(roleId);
    }

    private AuthRole requireRole(Long roleId) {
        AuthRole role = authRoleMapper.selectById(roleId);
        if (role == null) {
            throw new AuthException(ResultCode.AUTH_ROLE_NOT_FOUND);
        }
        return role;
    }

    private boolean isBuiltinRole(AuthRole role) {
        return (AccountType.ADMIN.getCode().equals(role.getAccountType())
                && AuthConstants.SUPER_ADMIN_ROLE_CODE.equals(role.getRoleCode()))
                || (AccountType.USER.getCode().equals(role.getAccountType())
                && AuthConstants.DEFAULT_USER_ROLE_CODE.equals(role.getRoleCode()));
    }
}
