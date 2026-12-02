package org.epsda.auth.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.enums.EnableStatus;
import org.epsda.auth.api.enums.PermissionType;
import org.epsda.auth.api.vo.PermissionTreeVO;
import org.epsda.auth.service.config.AuthServiceProperties;
import org.epsda.auth.service.converter.AuthConverter;
import org.epsda.auth.service.entity.AuthAccountRole;
import org.epsda.auth.service.entity.AuthPermission;
import org.epsda.auth.service.entity.AuthRole;
import org.epsda.auth.service.entity.AuthRolePermission;
import org.epsda.auth.service.mapper.AuthAccountRoleMapper;
import org.epsda.auth.service.mapper.AuthPermissionMapper;
import org.epsda.auth.service.mapper.AuthRoleMapper;
import org.epsda.auth.service.mapper.AuthRolePermissionMapper;
import org.epsda.auth.service.service.AuthPermissionCacheService;
import org.epsda.common.mybatisplus.constants.MybatisPlusConstants;
import org.epsda.common.redis.service.RedisService;
import org.epsda.common.security.constants.SecurityConstants;
import org.epsda.common.security.permission.PermissionFallbackLoader;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Created with IntelliJ IDEA.
 * Description: 账号角色与权限缓存加载、失效及菜单树构建服务实现（同时实现公共安全模块的缓存回源接口）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:40
 * Package Name: org.epsda.auth.service.service.impl
 * Project Name: epsda-java-base
 */
@Service
@RequiredArgsConstructor
public class AuthPermissionCacheServiceImpl implements AuthPermissionCacheService, PermissionFallbackLoader {

    private final AuthRoleMapper authRoleMapper;
    private final AuthPermissionMapper authPermissionMapper;
    private final AuthAccountRoleMapper authAccountRoleMapper;
    private final AuthRolePermissionMapper authRolePermissionMapper;
    private final AuthConverter authConverter;
    private final RedisService redisService;
    private final AuthServiceProperties properties;

    @Override
    public AccountAuthSnapshot refreshAccountAuthCache(String accountType, Long accountId) {
        List<AuthRole> enabledRoles = authRoleMapper.selectEnabledRolesByAccount(
                accountType,
                accountId,
                EnableStatus.ENABLED.getCode(),
                MybatisPlusConstants.NOT_DELETED
        );

        List<String> roleCodes = enabledRoles.stream()
                .map(AuthRole::getRoleCode)
                .distinct()
                .toList();

        List<String> permCodes;
        if (isSuperAdmin(accountType, roleCodes)) {
            permCodes = List.of(AuthConstants.ALL_PERMISSION);
        } else if (enabledRoles.isEmpty()) {
            permCodes = Collections.emptyList();
        } else {
            List<Long> roleIds = enabledRoles.stream().map(AuthRole::getId).toList();
            List<AuthPermission> permissions = authPermissionMapper.selectEnabledPermissionsByRoleIds(
                    roleIds,
                    accountType,
                    EnableStatus.ENABLED.getCode(),
                    MybatisPlusConstants.NOT_DELETED
            );
            permCodes = permissions.stream()
                    .map(AuthPermission::getPermCode)
                    .distinct()
                    .toList();
        }

        long ttlSeconds = properties.getPermissionCacheTtlSeconds();
        redisService.setCacheObject(
                SecurityConstants.buildRoleCacheKey(accountType, accountId),
                roleCodes,
                ttlSeconds,
                TimeUnit.SECONDS
        );
        redisService.setCacheObject(
                SecurityConstants.buildPermCacheKey(accountType, accountId),
                permCodes,
                ttlSeconds,
                TimeUnit.SECONDS
        );
        return new AccountAuthSnapshot(roleCodes, permCodes);
    }

    @Override
    public void evictAccountAuthCache(String accountType, Long accountId) {
        redisService.delete(List.of(
                SecurityConstants.buildRoleCacheKey(accountType, accountId),
                SecurityConstants.buildPermCacheKey(accountType, accountId)
        ));
    }

    @Override
    public void evictByRoleId(Long roleId) {
        List<AuthAccountRole> bindings = authAccountRoleMapper.selectList(
                new LambdaQueryWrapper<AuthAccountRole>()
                        .select(AuthAccountRole::getAccountType, AuthAccountRole::getAccountId)
                        .eq(AuthAccountRole::getRoleId, roleId)
        );
        evictBindings(bindings);
    }

    @Override
    public void evictByPermissionId(Long permissionId) {
        List<AuthRolePermission> rolePerms = authRolePermissionMapper.selectList(
                new LambdaQueryWrapper<AuthRolePermission>()
                        .select(AuthRolePermission::getRoleId)
                        .eq(AuthRolePermission::getPermissionId, permissionId)
        );
        if (rolePerms.isEmpty()) {
            return;
        }
        Set<Long> roleIds = new HashSet<>();
        for (AuthRolePermission item : rolePerms) {
            roleIds.add(item.getRoleId());
        }
        List<AuthAccountRole> bindings = authAccountRoleMapper.selectList(
                new LambdaQueryWrapper<AuthAccountRole>()
                        .select(AuthAccountRole::getAccountType, AuthAccountRole::getAccountId)
                        .in(AuthAccountRole::getRoleId, roleIds)
        );
        evictBindings(bindings);
    }

    @Override
    public List<PermissionTreeVO> buildMenuTree(String accountType, Long accountId) {
        List<AuthRole> enabledRoles = authRoleMapper.selectEnabledRolesByAccount(
                accountType,
                accountId,
                EnableStatus.ENABLED.getCode(),
                MybatisPlusConstants.NOT_DELETED
        );
        List<String> roleCodes = enabledRoles.stream().map(AuthRole::getRoleCode).toList();

        List<AuthPermission> rawPermissions;
        if (isSuperAdmin(accountType, roleCodes)) {
            rawPermissions = authPermissionMapper.selectList(
                    new LambdaQueryWrapper<AuthPermission>()
                            .eq(AuthPermission::getAccountType, accountType)
                            .eq(AuthPermission::getStatus, EnableStatus.ENABLED.getCode())
                            .ne(AuthPermission::getPermType, PermissionType.BUTTON.getCode())
                            .orderByAsc(AuthPermission::getSort, AuthPermission::getId)
            );
        } else if (enabledRoles.isEmpty()) {
            rawPermissions = Collections.emptyList();
        } else {
            List<Long> roleIds = enabledRoles.stream().map(AuthRole::getId).toList();
            rawPermissions = authPermissionMapper.selectEnabledPermissionsByRoleIds(
                            roleIds,
                            accountType,
                            EnableStatus.ENABLED.getCode(),
                            MybatisPlusConstants.NOT_DELETED
                    ).stream()
                    .filter(item -> !Integer.valueOf(PermissionType.BUTTON.getCode()).equals(item.getPermType()))
                    .toList();
        }
        return buildPermissionTree(rawPermissions);
    }

    @Override
    public List<PermissionTreeVO> buildPermissionTree(List<AuthPermission> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, PermissionTreeVO> nodeMap = new HashMap<>(permissions.size());
        List<PermissionTreeVO> orderedNodes = new ArrayList<>(permissions.size());
        for (AuthPermission permission : permissions) {
            PermissionTreeVO node = authConverter.toPermissionTreeVO(permission);
            node.setChildren(new ArrayList<>());
            nodeMap.put(node.getId(), node);
            orderedNodes.add(node);
        }

        List<PermissionTreeVO> roots = new ArrayList<>();
        for (PermissionTreeVO node : orderedNodes) {
            Long parentId = node.getParentId();
            if (parentId == null || parentId == AuthConstants.ROOT_PERMISSION_PARENT_ID) {
                roots.add(node);
            } else {
                PermissionTreeVO parent = nodeMap.get(parentId);
                if (parent != null) {
                    parent.getChildren().add(node);
                } else {
                    roots.add(node);
                }
            }
        }
        return roots;
    }

    @Override
    public List<String> loadPermissions(String loginType, Long accountId) {
        return refreshAccountAuthCache(loginType, accountId).permissions();
    }

    @Override
    public List<String> loadRoles(String loginType, Long accountId) {
        return refreshAccountAuthCache(loginType, accountId).roles();
    }

    private boolean isSuperAdmin(String accountType, List<String> roleCodes) {
        return AccountType.ADMIN.getCode().equals(accountType)
                && roleCodes.contains(AuthConstants.SUPER_ADMIN_ROLE_CODE);
    }

    private void evictBindings(List<AuthAccountRole> bindings) {
        if (bindings == null || bindings.isEmpty()) {
            return;
        }
        List<String> keys = new ArrayList<>(bindings.size() * 2);
        for (AuthAccountRole binding : bindings) {
            keys.add(SecurityConstants.buildRoleCacheKey(binding.getAccountType(), binding.getAccountId()));
            keys.add(SecurityConstants.buildPermCacheKey(binding.getAccountType(), binding.getAccountId()));
        }
        redisService.delete(keys);
    }
}
