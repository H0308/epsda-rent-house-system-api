package org.epsda.auth.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.api.dto.PermissionSaveRequest;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.enums.EnableStatus;
import org.epsda.auth.api.vo.PermissionTreeVO;
import org.epsda.auth.service.entity.AuthPermission;
import org.epsda.auth.service.entity.AuthRolePermission;
import org.epsda.auth.service.mapper.AuthPermissionMapper;
import org.epsda.auth.service.mapper.AuthRolePermissionMapper;
import org.epsda.auth.service.security.AdminPrivilegeGuard;
import org.epsda.auth.service.service.AuthPermissionCacheService;
import org.epsda.auth.service.service.PermissionManageService;
import org.epsda.common.bizexception.exception.AuthException;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.mybatisplus.constants.MybatisPlusConstants;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: RBAC 权限与菜单资源管理服务实现
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:40
 * Package Name: org.epsda.auth.service.service.impl
 * Project Name: epsda-java-base
 */
@Service
@RequiredArgsConstructor
public class PermissionManageServiceImpl implements PermissionManageService {

    private final AuthPermissionMapper authPermissionMapper;
    private final AuthRolePermissionMapper authRolePermissionMapper;
    private final AuthPermissionCacheService permissionCacheService;
    private final AdminPrivilegeGuard adminPrivilegeGuard;

    @Override
    public List<PermissionTreeVO> listPermissionTree(AccountType accountType) {
        LambdaQueryWrapper<AuthPermission> wrapper = new LambdaQueryWrapper<AuthPermission>()
                .orderByAsc(AuthPermission::getSort, AuthPermission::getId);
        if (accountType != null) {
            wrapper.eq(AuthPermission::getAccountType, accountType.getCode());
        }
        List<AuthPermission> permissions = authPermissionMapper.selectList(wrapper);
        return permissionCacheService.buildPermissionTree(permissions);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPermission(PermissionSaveRequest request) {
        String accountType = request.getAccountType().getCode();
        String permCode = request.getPermCode().trim();
        adminPrivilegeGuard.assertCanSavePermissionCode(permCode);
        long parentId = request.getParentId() == null ? AuthConstants.ROOT_PERMISSION_PARENT_ID : request.getParentId();

        validateParent(parentId, accountType, null);

        Long count = authPermissionMapper.selectCount(
                new LambdaQueryWrapper<AuthPermission>()
                        .eq(AuthPermission::getAccountType, accountType)
                        .eq(AuthPermission::getPermCode, permCode)
        );
        if (count != null && count > 0L) {
            throw new AuthException(ResultCode.AUTH_PERMISSION_CODE_ALREADY_EXISTS);
        }

        AuthPermission permission = new AuthPermission();
        permission.setAccountType(accountType);
        permission.setParentId(parentId);
        permission.setPermType(request.getPermType().getCode());
        permission.setPermName(request.getPermName().trim());
        permission.setPermCode(permCode);
        permission.setRoutePath(safeTrim(request.getRoutePath()));
        permission.setComponent(safeTrim(request.getComponent()));
        permission.setIcon(safeTrim(request.getIcon()));
        permission.setSort(request.getSort() == null ? AuthConstants.DEFAULT_SORT : request.getSort());
        permission.setStatus(request.getStatus() == null ? EnableStatus.ENABLED.getCode() : request.getStatus().getCode());

        try {
            authPermissionMapper.insert(permission);
        } catch (DuplicateKeyException ex) {
            throw new AuthException(ResultCode.AUTH_PERMISSION_CODE_ALREADY_EXISTS);
        }
        return permission.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePermission(Long permissionId, PermissionSaveRequest request) {
        AuthPermission existing = requirePermission(permissionId);
        adminPrivilegeGuard.assertCanManagePermission(existing);
        String accountType = request.getAccountType().getCode();
        String permCode = request.getPermCode().trim();
        adminPrivilegeGuard.assertCanSavePermissionCode(permCode);
        long parentId = request.getParentId() == null ? AuthConstants.ROOT_PERMISSION_PARENT_ID : request.getParentId();

        validateParent(parentId, accountType, permissionId);

        Long duplicateCount = authPermissionMapper.selectCount(
                new LambdaQueryWrapper<AuthPermission>()
                        .eq(AuthPermission::getAccountType, accountType)
                        .eq(AuthPermission::getPermCode, permCode)
                        .ne(AuthPermission::getId, permissionId)
        );
        if (duplicateCount != null && duplicateCount > 0L) {
            throw new AuthException(ResultCode.AUTH_PERMISSION_CODE_ALREADY_EXISTS);
        }

        AuthPermission updateEntity = new AuthPermission();
        updateEntity.setAccountType(accountType);
        updateEntity.setParentId(parentId);
        updateEntity.setPermType(request.getPermType().getCode());
        updateEntity.setPermName(request.getPermName().trim());
        updateEntity.setPermCode(permCode);
        updateEntity.setRoutePath(request.getRoutePath() == null ? existing.getRoutePath() : safeTrim(request.getRoutePath()));
        updateEntity.setComponent(request.getComponent() == null ? existing.getComponent() : safeTrim(request.getComponent()));
        updateEntity.setIcon(request.getIcon() == null ? existing.getIcon() : safeTrim(request.getIcon()));
        updateEntity.setSort(request.getSort() == null ? existing.getSort() : request.getSort());
        updateEntity.setStatus(request.getStatus() == null ? existing.getStatus() : request.getStatus().getCode());

        authPermissionMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<AuthPermission>().eq(AuthPermission::getId, permissionId)
        );

        permissionCacheService.evictByPermissionId(permissionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePermission(Long permissionId) {
        AuthPermission existing = requirePermission(permissionId);
        adminPrivilegeGuard.assertCanManagePermission(existing);

        Long childCount = authPermissionMapper.selectCount(
                new LambdaQueryWrapper<AuthPermission>().eq(AuthPermission::getParentId, permissionId)
        );
        if (childCount != null && childCount > 0L) {
            throw new AuthException(ResultCode.AUTH_PERMISSION_HAS_CHILDREN);
        }

        permissionCacheService.evictByPermissionId(permissionId);
        authPermissionMapper.deleteById(existing);

        authRolePermissionMapper.update(
                new AuthRolePermission(),
                new LambdaUpdateWrapper<AuthRolePermission>()
                        .eq(AuthRolePermission::getPermissionId, permissionId)
                        .setSql(MybatisPlusConstants.LOGIC_DELETE_SET_SQL)
        );
    }

    private AuthPermission requirePermission(Long permissionId) {
        AuthPermission permission = authPermissionMapper.selectById(permissionId);
        if (permission == null) {
            throw new AuthException(ResultCode.AUTH_PERMISSION_NOT_FOUND);
        }
        return permission;
    }

    private void validateParent(long parentId, String accountType, Long selfId) {
        if (parentId == AuthConstants.ROOT_PERMISSION_PARENT_ID) {
            return;
        }
        if (selfId != null && selfId.equals(parentId)) {
            throw new AuthException(ResultCode.INVALID_PARAMETER);
        }
        AuthPermission parent = authPermissionMapper.selectById(parentId);
        if (parent == null || !accountType.equals(parent.getAccountType())) {
            throw new AuthException(ResultCode.AUTH_PERMISSION_NOT_FOUND);
        }
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }
}
