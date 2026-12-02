package org.epsda.auth.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.dto.AssignRolesRequest;
import org.epsda.auth.api.dto.PageQueryRequest;
import org.epsda.auth.api.dto.StatusUpdateRequest;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.enums.EnableStatus;
import org.epsda.auth.api.vo.UserAccountVO;
import org.epsda.auth.service.converter.AuthConverter;
import org.epsda.auth.service.entity.AuthAccountRole;
import org.epsda.auth.service.entity.AuthRole;
import org.epsda.auth.service.entity.AuthUser;
import org.epsda.auth.service.mapper.AuthAccountRoleMapper;
import org.epsda.auth.service.mapper.AuthRoleMapper;
import org.epsda.auth.service.mapper.AuthUserMapper;
import org.epsda.auth.service.service.AuthPermissionCacheService;
import org.epsda.auth.service.service.PasswordResetService;
import org.epsda.auth.service.service.SystemParamService;
import org.epsda.auth.service.service.UserManageService;
import org.epsda.common.bizexception.exception.AuthException;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.domain.response.PageResult;
import org.epsda.common.mybatisplus.constants.MybatisPlusConstants;
import org.epsda.common.security.core.StpKit;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Created with IntelliJ IDEA.
 * Description: 后台普通用户管理服务实现
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:40
 * Package Name: org.epsda.auth.service.service.impl
 * Project Name: epsda-java-base
 */
@Service
@RequiredArgsConstructor
public class UserManageServiceImpl implements UserManageService {

    private final AuthUserMapper authUserMapper;
    private final AuthRoleMapper authRoleMapper;
    private final AuthAccountRoleMapper authAccountRoleMapper;
    private final AuthPermissionCacheService permissionCacheService;
    private final AuthConverter authConverter;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetService passwordResetService;
    private final SystemParamService systemParamService;

    @Override
    public PageResult<UserAccountVO> pageUsers(PageQueryRequest query) {
        LambdaQueryWrapper<AuthUser> wrapper = new LambdaQueryWrapper<AuthUser>()
                .orderByDesc(AuthUser::getCreateTime, AuthUser::getId);
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.likeRight(AuthUser::getEmail, keyword)
                    .or()
                    .likeRight(AuthUser::getNickname, keyword));
        }
        if (query.getStatus() != null) {
            wrapper.eq(AuthUser::getStatus, query.getStatus().getCode());
        }

        Page<AuthUser> page = authUserMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        if (page.getRecords().isEmpty()) {
            return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), Collections.emptyList());
        }

        List<Long> userIds = page.getRecords().stream().map(AuthUser::getId).toList();
        List<AuthAccountRole> bindings = authAccountRoleMapper.selectList(
                new LambdaQueryWrapper<AuthAccountRole>()
                        .select(AuthAccountRole::getAccountId, AuthAccountRole::getRoleId)
                        .eq(AuthAccountRole::getAccountType, AccountType.USER.getCode())
                        .in(AuthAccountRole::getAccountId, userIds)
        );
        Map<Long, List<String>> roleMap = bindings.stream().collect(Collectors.groupingBy(
                AuthAccountRole::getAccountId,
                Collectors.mapping(item -> String.valueOf(item.getRoleId()), Collectors.toList())
        ));

        List<UserAccountVO> records = page.getRecords().stream()
                .map(user -> {
                    UserAccountVO vo = authConverter.toUserAccountVO(user);
                    vo.setRoleIds(roleMap.getOrDefault(user.getId(), Collections.emptyList()));
                    return vo;
                })
                .toList();
        return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(Long userId, StatusUpdateRequest request) {
        AuthUser existing = requireUser(userId);
        AuthUser updateEntity = new AuthUser();
        updateEntity.setStatus(request.getStatus().getCode());
        authUserMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<AuthUser>().eq(AuthUser::getId, existing.getId())
        );

        if (request.getStatus() == EnableStatus.DISABLED) {
            StpKit.USER.kickout(userId);
            permissionCacheService.evictAccountAuthCache(AccountType.USER.getCode(), userId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long userId) {
        AuthUser existing = requireUser(userId);
        authUserMapper.deleteById(existing);

        authAccountRoleMapper.update(
                new AuthAccountRole(),
                new LambdaUpdateWrapper<AuthAccountRole>()
                        .eq(AuthAccountRole::getAccountType, AccountType.USER.getCode())
                        .eq(AuthAccountRole::getAccountId, userId)
                        .setSql(MybatisPlusConstants.LOGIC_DELETE_SET_SQL)
        );

        StpKit.USER.kickout(userId);
        permissionCacheService.evictAccountAuthCache(AccountType.USER.getCode(), userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, AssignRolesRequest request) {
        requireUser(userId);
        Set<Long> uniqueRoleIds = request.getRoleIds() == null
                ? Collections.emptySet()
                : new LinkedHashSet<>(request.getRoleIds());

        if (!uniqueRoleIds.isEmpty()) {
            List<AuthRole> roles = authRoleMapper.selectList(
                    new LambdaQueryWrapper<AuthRole>()
                            .select(AuthRole::getId)
                            .eq(AuthRole::getAccountType, AccountType.USER.getCode())
                            .in(AuthRole::getId, uniqueRoleIds)
            );
            if (roles.size() != uniqueRoleIds.size()) {
                throw new AuthException(ResultCode.AUTH_ROLE_NOT_FOUND);
            }
        }

        authAccountRoleMapper.update(
                new AuthAccountRole(),
                new LambdaUpdateWrapper<AuthAccountRole>()
                        .eq(AuthAccountRole::getAccountType, AccountType.USER.getCode())
                        .eq(AuthAccountRole::getAccountId, userId)
                        .setSql(MybatisPlusConstants.LOGIC_DELETE_SET_SQL)
        );

        if (!uniqueRoleIds.isEmpty()) {
            List<AuthAccountRole> newBindings = uniqueRoleIds.stream()
                    .map(roleId -> {
                        AuthAccountRole binding = new AuthAccountRole();
                        binding.setAccountType(AccountType.USER.getCode());
                        binding.setAccountId(userId);
                        binding.setRoleId(roleId);
                        return binding;
                    })
                    .toList();
            authAccountRoleMapper.insert(newBindings);
        }

        permissionCacheService.evictAccountAuthCache(AccountType.USER.getCode(), userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String resetUserAvatar(Long userId) {
        AuthUser existing = requireUser(userId);
        String defaultAvatarUrl = systemParamService.getDefaultAvatarUrl();
        AuthUser updateEntity = new AuthUser();
        updateEntity.setAvatar(defaultAvatarUrl);
        authUserMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<AuthUser>().eq(AuthUser::getId, existing.getId())
        );
        return defaultAvatarUrl;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetUserPassword(Long userId) {
        AuthUser existing = requireUser(userId);
        passwordResetService.assertMailServiceAvailable();
        passwordResetService.acquireResetCooldown(AccountType.USER, existing.getId());

        try {
            String newPassword = passwordResetService.generateRandomPassword();
            AuthUser updateEntity = new AuthUser();
            updateEntity.setPassword(passwordEncoder.encode(newPassword));
            authUserMapper.update(
                    updateEntity,
                    new LambdaUpdateWrapper<AuthUser>().eq(AuthUser::getId, existing.getId())
            );
            passwordResetService.sendResetPasswordMail(existing.getEmail(), newPassword, true);
        } catch (RuntimeException ex) {
            passwordResetService.releaseResetCooldown(AccountType.USER, existing.getId());
            throw ex;
        }

        passwordResetService.clearPasswordFailLock(AccountType.USER, existing.getEmail());
        StpKit.USER.kickout(existing.getId());
    }

    private AuthUser requireUser(Long userId) {
        AuthUser user = authUserMapper.selectById(userId);
        if (user == null) {
            throw new AuthException(ResultCode.AUTH_ACCOUNT_NOT_FOUND);
        }
        return user;
    }
}
