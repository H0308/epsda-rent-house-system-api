package org.epsda.auth.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.dto.AdminCreateRequest;
import org.epsda.auth.api.dto.AdminUpdateRequest;
import org.epsda.auth.api.dto.AssignRolesRequest;
import org.epsda.auth.api.dto.PageQueryRequest;
import org.epsda.auth.api.dto.StatusUpdateRequest;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.enums.EnableStatus;
import org.epsda.auth.api.vo.AdminAccountVO;
import org.epsda.auth.service.converter.AuthConverter;
import org.epsda.auth.service.entity.AuthAccountRole;
import org.epsda.auth.service.entity.AuthAdmin;
import org.epsda.auth.service.entity.AuthRole;
import org.epsda.auth.service.mapper.AuthAccountRoleMapper;
import org.epsda.auth.service.mapper.AuthAdminMapper;
import org.epsda.auth.service.mapper.AuthRoleMapper;
import org.epsda.auth.service.security.AdminPrivilegeGuard;
import org.epsda.auth.service.service.AdminManageService;
import org.epsda.auth.service.service.AuthPermissionCacheService;
import org.epsda.auth.service.service.PasswordResetService;
import org.epsda.auth.service.service.SystemParamService;
import org.epsda.auth.service.service.VerifyCodeService;
import org.epsda.common.bizexception.exception.AuthException;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.domain.response.PageResult;
import org.epsda.common.mybatisplus.constants.MybatisPlusConstants;
import org.epsda.common.security.core.StpKit;
import org.springframework.dao.DuplicateKeyException;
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
 * Description: 后台管理员账号管理服务实现
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:40
 * Package Name: org.epsda.auth.service.service.impl
 * Project Name: epsda-java-base
 */
@Service
@RequiredArgsConstructor
public class AdminManageServiceImpl implements AdminManageService {

    private final AuthAdminMapper authAdminMapper;
    private final AuthRoleMapper authRoleMapper;
    private final AuthAccountRoleMapper authAccountRoleMapper;
    private final AuthPermissionCacheService permissionCacheService;
    private final VerifyCodeService verifyCodeService;
    private final AuthConverter authConverter;
    private final PasswordEncoder passwordEncoder;
    private final AdminPrivilegeGuard adminPrivilegeGuard;
    private final PasswordResetService passwordResetService;
    private final SystemParamService systemParamService;

    @Override
    public PageResult<AdminAccountVO> pageAdmins(PageQueryRequest query) {
        LambdaQueryWrapper<AuthAdmin> wrapper = new LambdaQueryWrapper<AuthAdmin>()
                .orderByDesc(AuthAdmin::getCreateTime, AuthAdmin::getId);
        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.likeRight(AuthAdmin::getEmail, keyword)
                    .or()
                    .likeRight(AuthAdmin::getUsername, keyword)
                    .or()
                    .likeRight(AuthAdmin::getNickname, keyword));
        }
        if (query.getStatus() != null) {
            wrapper.eq(AuthAdmin::getStatus, query.getStatus().getCode());
        }

        Page<AuthAdmin> page = authAdminMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        if (page.getRecords().isEmpty()) {
            return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), Collections.emptyList());
        }

        List<Long> adminIds = page.getRecords().stream().map(AuthAdmin::getId).toList();
        Map<Long, List<String>> roleMap = loadAccountRoleIdMap(AccountType.ADMIN.getCode(), adminIds);

        List<AdminAccountVO> records = page.getRecords().stream()
                .map(admin -> {
                    AdminAccountVO vo = authConverter.toAdminAccountVO(admin);
                    vo.setRoleIds(roleMap.getOrDefault(admin.getId(), Collections.emptyList()));
                    return vo;
                })
                .toList();
        return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAdmin(AdminCreateRequest request) {
        adminPrivilegeGuard.assertCanAssignAdminRoles(null, request.getRoleIds());

        String email = verifyCodeService.normalizeEmail(request.getEmail());
        String username = request.getUsername().trim();

        Long emailCount = authAdminMapper.selectCount(
                new LambdaQueryWrapper<AuthAdmin>().eq(AuthAdmin::getEmail, email)
        );
        if (emailCount != null && emailCount > 0L) {
            throw new AuthException(ResultCode.AUTH_EMAIL_ALREADY_EXISTS);
        }

        Long usernameCount = authAdminMapper.selectCount(
                new LambdaQueryWrapper<AuthAdmin>().eq(AuthAdmin::getUsername, username)
        );
        if (usernameCount != null && usernameCount > 0L) {
            throw new AuthException(ResultCode.AUTH_USERNAME_ALREADY_EXISTS);
        }

        AuthAdmin admin = new AuthAdmin();
        admin.setEmail(email);
        admin.setUsername(username);
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        admin.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname().trim() : username);
        admin.setAvatar(systemParamService.getDefaultAvatarUrl());
        admin.setStatus(EnableStatus.ENABLED.getCode());

        try {
            authAdminMapper.insert(admin);
        } catch (DuplicateKeyException ex) {
            throw new AuthException(ResultCode.RESOURCE_CONFLICT);
        }

        if (request.getRoleIds() != null && !request.getRoleIds().isEmpty()) {
            replaceAccountRoles(AccountType.ADMIN.getCode(), admin.getId(), request.getRoleIds());
        }
        return admin.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAdmin(Long adminId, AdminUpdateRequest request) {
        AuthAdmin existing = requireAdmin(adminId);
        adminPrivilegeGuard.assertCanOperateAdmin(existing.getId());

        AuthAdmin updateEntity = new AuthAdmin();
        if (!StringUtils.hasText(request.getNickname())) {
            return;
        }
        updateEntity.setNickname(request.getNickname().trim());
        authAdminMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<AuthAdmin>().eq(AuthAdmin::getId, existing.getId())
        );
        StpKit.syncOperatorSnapshot(StpKit.ADMIN, existing.getId(), existing.getEmail(),
                updateEntity.getNickname(), false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String resetAdminAvatar(Long adminId) {
        AuthAdmin existing = requireAdmin(adminId);
        adminPrivilegeGuard.assertCanOperateAdmin(existing.getId());

        String defaultAvatarUrl = systemParamService.getDefaultAvatarUrl();
        AuthAdmin updateEntity = new AuthAdmin();
        updateEntity.setAvatar(defaultAvatarUrl);
        authAdminMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<AuthAdmin>().eq(AuthAdmin::getId, existing.getId())
        );
        return defaultAvatarUrl;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetAdminPassword(Long adminId) {
        if (isCurrentAdmin(adminId)) {
            throw new AuthException(ResultCode.AUTH_SELF_OPERATION_FORBIDDEN);
        }
        AuthAdmin existing = requireAdmin(adminId);
        adminPrivilegeGuard.assertCanOperateAdmin(existing.getId());
        passwordResetService.assertMailServiceAvailable();
        passwordResetService.acquireResetCooldown(AccountType.ADMIN, existing.getId());

        try {
            String newPassword = passwordResetService.generateRandomPassword();
            AuthAdmin updateEntity = new AuthAdmin();
            updateEntity.setPassword(passwordEncoder.encode(newPassword));
            authAdminMapper.update(
                    updateEntity,
                    new LambdaUpdateWrapper<AuthAdmin>().eq(AuthAdmin::getId, existing.getId())
            );
            passwordResetService.sendResetPasswordMail(existing.getEmail(), newPassword, true);
        } catch (RuntimeException ex) {
            passwordResetService.releaseResetCooldown(AccountType.ADMIN, existing.getId());
            throw ex;
        }

        passwordResetService.clearPasswordFailLock(AccountType.ADMIN, existing.getEmail());
        StpKit.ADMIN.kickout(existing.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAdminStatus(Long adminId, StatusUpdateRequest request) {
        AuthAdmin existing = requireAdmin(adminId);
        if (request.getStatus() == EnableStatus.DISABLED && isCurrentAdmin(adminId)) {
            throw new AuthException(ResultCode.AUTH_SELF_OPERATION_FORBIDDEN);
        }
        adminPrivilegeGuard.assertCanOperateAdmin(existing.getId());

        AuthAdmin updateEntity = new AuthAdmin();
        updateEntity.setStatus(request.getStatus().getCode());
        authAdminMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<AuthAdmin>().eq(AuthAdmin::getId, existing.getId())
        );

        if (request.getStatus() == EnableStatus.DISABLED) {
            StpKit.ADMIN.kickout(adminId);
            permissionCacheService.evictAccountAuthCache(AccountType.ADMIN.getCode(), adminId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAdmin(Long adminId) {
        if (isCurrentAdmin(adminId)) {
            throw new AuthException(ResultCode.AUTH_SELF_OPERATION_FORBIDDEN);
        }
        AuthAdmin existing = requireAdmin(adminId);
        adminPrivilegeGuard.assertCanOperateAdmin(existing.getId());
        authAdminMapper.deleteById(existing);

        authAccountRoleMapper.update(
                new AuthAccountRole(),
                new LambdaUpdateWrapper<AuthAccountRole>()
                        .eq(AuthAccountRole::getAccountType, AccountType.ADMIN.getCode())
                        .eq(AuthAccountRole::getAccountId, adminId)
                        .setSql(MybatisPlusConstants.LOGIC_DELETE_SET_SQL)
        );

        StpKit.ADMIN.kickout(adminId);
        permissionCacheService.evictAccountAuthCache(AccountType.ADMIN.getCode(), adminId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long adminId, AssignRolesRequest request) {
        requireAdmin(adminId);
        adminPrivilegeGuard.assertCanAssignAdminRoles(adminId, request.getRoleIds());
        replaceAccountRoles(AccountType.ADMIN.getCode(), adminId, request.getRoleIds());
        permissionCacheService.evictAccountAuthCache(AccountType.ADMIN.getCode(), adminId);
    }

    private AuthAdmin requireAdmin(Long adminId) {
        AuthAdmin admin = authAdminMapper.selectById(adminId);
        if (admin == null) {
            throw new AuthException(ResultCode.AUTH_ACCOUNT_NOT_FOUND);
        }
        return admin;
    }

    private boolean isCurrentAdmin(Long targetAdminId) {
        Long currentAdminId = StpKit.ADMIN.getLoginIdAsLong();
        return currentAdminId.equals(targetAdminId);
    }

    private void replaceAccountRoles(String accountType, Long accountId, List<Long> roleIds) {
        Set<Long> uniqueRoleIds = roleIds == null ? Collections.emptySet() : new LinkedHashSet<>(roleIds);
        if (!uniqueRoleIds.isEmpty()) {
            List<AuthRole> roles = authRoleMapper.selectList(
                    new LambdaQueryWrapper<AuthRole>()
                            .select(AuthRole::getId)
                            .eq(AuthRole::getAccountType, accountType)
                            .in(AuthRole::getId, uniqueRoleIds)
            );
            if (roles.size() != uniqueRoleIds.size()) {
                throw new AuthException(ResultCode.AUTH_ROLE_NOT_FOUND);
            }
        }

        authAccountRoleMapper.update(
                new AuthAccountRole(),
                new LambdaUpdateWrapper<AuthAccountRole>()
                        .eq(AuthAccountRole::getAccountType, accountType)
                        .eq(AuthAccountRole::getAccountId, accountId)
                        .setSql(MybatisPlusConstants.LOGIC_DELETE_SET_SQL)
        );

        if (!uniqueRoleIds.isEmpty()) {
            List<AuthAccountRole> newBindings = uniqueRoleIds.stream()
                    .map(roleId -> {
                        AuthAccountRole binding = new AuthAccountRole();
                        binding.setAccountType(accountType);
                        binding.setAccountId(accountId);
                        binding.setRoleId(roleId);
                        return binding;
                    })
                    .toList();
            authAccountRoleMapper.insert(newBindings);
        }
    }

    private Map<Long, List<String>> loadAccountRoleIdMap(String accountType, List<Long> accountIds) {
        List<AuthAccountRole> bindings = authAccountRoleMapper.selectList(
                new LambdaQueryWrapper<AuthAccountRole>()
                        .select(AuthAccountRole::getAccountId, AuthAccountRole::getRoleId)
                        .eq(AuthAccountRole::getAccountType, accountType)
                        .in(AuthAccountRole::getAccountId, accountIds)
        );
        return bindings.stream().collect(Collectors.groupingBy(
                AuthAccountRole::getAccountId,
                Collectors.mapping(item -> String.valueOf(item.getRoleId()), Collectors.toList())
        ));
    }
}
