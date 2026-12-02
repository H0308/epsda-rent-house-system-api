package org.epsda.auth.service.service.impl;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpLogic;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.constants.AuthCacheConstants;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.api.dto.ChangePasswordRequest;
import org.epsda.auth.api.dto.EmailLoginRequest;
import org.epsda.auth.api.dto.UserRegisterRequest;
import org.epsda.auth.api.dto.UserResetPasswordRequest;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.enums.CaptchaScene;
import org.epsda.auth.api.enums.EnableStatus;
import org.epsda.auth.api.enums.LoginMethod;
import org.epsda.auth.api.enums.VerifyCodeScene;
import org.epsda.auth.api.vo.AdminProfileVO;
import org.epsda.auth.api.vo.LoginResponse;
import org.epsda.auth.api.vo.UserProfileVO;
import org.epsda.auth.service.config.AuthServiceProperties;
import org.epsda.auth.service.converter.AuthConverter;
import org.epsda.auth.service.entity.AuthAccountRole;
import org.epsda.auth.service.entity.AuthAdmin;
import org.epsda.auth.service.entity.AuthRole;
import org.epsda.auth.service.entity.AuthUser;
import org.epsda.auth.service.mapper.AuthAccountRoleMapper;
import org.epsda.auth.service.mapper.AuthAdminMapper;
import org.epsda.auth.service.mapper.AuthRoleMapper;
import org.epsda.auth.service.mapper.AuthUserMapper;
import org.epsda.auth.service.service.AuthPermissionCacheService;
import org.epsda.auth.service.service.AuthService;
import org.epsda.auth.service.service.CaptchaService;
import org.epsda.auth.service.service.PasswordResetService;
import org.epsda.auth.service.service.SystemParamService;
import org.epsda.auth.service.service.VerifyCodeService;
import org.epsda.common.aliyunoss.utils.FileTypeCheckUtil;
import org.epsda.common.aliyunoss.utils.OssFileUtil;
import org.epsda.common.bizexception.exception.AuthException;
import org.epsda.common.bizexception.exception.OssException;
import org.epsda.common.domain.enums.FileType;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.redis.service.RedisService;
import org.epsda.common.security.core.StpKit;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

/**
 * Created with IntelliJ IDEA.
 * Description: 管理员与普通用户注册、登录、登出及个人会话服务实现
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:40
 * Package Name: org.epsda.auth.service.service.impl
 * Project Name: epsda-java-base
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String EMAIL_AT_SYMBOL = "@";

    private final AuthAdminMapper authAdminMapper;
    private final AuthUserMapper authUserMapper;
    private final AuthRoleMapper authRoleMapper;
    private final AuthAccountRoleMapper authAccountRoleMapper;
    private final VerifyCodeService verifyCodeService;
    private final AuthPermissionCacheService permissionCacheService;
    private final AuthConverter authConverter;
    private final RedisService redisService;
    private final AuthServiceProperties properties;
    private final PasswordEncoder passwordEncoder;
    private final OssFileUtil ossFileUtil;
    private final PasswordResetService passwordResetService;
    private final CaptchaService captchaService;
    private final SystemParamService systemParamService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void registerUser(UserRegisterRequest request) {
        if (!systemParamService.isUserRegisterEnabled()) {
            throw new AuthException(ResultCode.AUTH_REGISTER_DISABLED);
        }
        String email = verifyCodeService.normalizeEmail(request.getEmail());
        Long existingCount = authUserMapper.selectCount(
                new LambdaQueryWrapper<AuthUser>().eq(AuthUser::getEmail, email)
        );
        if (existingCount != null && existingCount > 0L) {
            throw new AuthException(ResultCode.AUTH_EMAIL_ALREADY_EXISTS);
        }

        verifyCodeService.verifyAndConsume(AccountType.USER, VerifyCodeScene.REGISTER, email, request.getVerifyCode());

        AuthUser user = new AuthUser();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(resolveNickname(request.getNickname(), email));
        user.setAvatar(systemParamService.getDefaultAvatarUrl());
        user.setStatus(EnableStatus.ENABLED.getCode());

        try {
            authUserMapper.insert(user);
        } catch (DuplicateKeyException ex) {
            throw new AuthException(ResultCode.AUTH_EMAIL_ALREADY_EXISTS);
        }

        AuthRole defaultRole = authRoleMapper.selectOne(
                new LambdaQueryWrapper<AuthRole>()
                        .select(AuthRole::getId)
                        .eq(AuthRole::getAccountType, AccountType.USER.getCode())
                        .eq(AuthRole::getRoleCode, AuthConstants.DEFAULT_USER_ROLE_CODE)
        );
        if (defaultRole != null) {
            AuthAccountRole binding = new AuthAccountRole();
            binding.setAccountType(AccountType.USER.getCode());
            binding.setAccountId(user.getId());
            binding.setRoleId(defaultRole.getId());
            authAccountRoleMapper.insert(binding);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetUserPassword(UserResetPasswordRequest request) {
        passwordResetService.assertMailServiceAvailable();
        String email = verifyCodeService.normalizeEmail(request.getEmail());
        AuthUser user = authUserMapper.selectOne(
                new LambdaQueryWrapper<AuthUser>().eq(AuthUser::getEmail, email)
        );
        if (user == null) {
            throw new AuthException(ResultCode.AUTH_ACCOUNT_NOT_FOUND);
        }
        if (!Integer.valueOf(EnableStatus.ENABLED.getCode()).equals(user.getStatus())) {
            throw new AuthException(ResultCode.AUTH_ACCOUNT_DISABLED);
        }

        verifyCodeService.verifyAndConsume(AccountType.USER, VerifyCodeScene.RESET_PASSWORD, email, request.getVerifyCode());

        String newPassword = passwordResetService.generateRandomPassword();
        AuthUser updateEntity = new AuthUser();
        updateEntity.setPassword(passwordEncoder.encode(newPassword));
        authUserMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<AuthUser>().eq(AuthUser::getId, user.getId())
        );

        passwordResetService.sendResetPasswordMail(user.getEmail(), newPassword, false);
        passwordResetService.clearPasswordFailLock(AccountType.USER, user.getEmail());
        StpKit.USER.kickout(user.getId());
    }

    @Override
    public LoginResponse loginAdmin(EmailLoginRequest request) {
        validateLoginRequest(request);
        String email = verifyCodeService.normalizeEmail(request.getEmail());
        if (request.getLoginMethod() == LoginMethod.PASSWORD || properties.getCaptcha().resolveEmailCodeLoginRequired()) {
            captchaService.verifyRequiredTicket(
                    CaptchaScene.ADMIN_LOGIN,
                    AccountType.ADMIN,
                    email,
                    request.getCaptchaToken()
            );
        }
        AuthAdmin admin = authAdminMapper.selectOne(
                new LambdaQueryWrapper<AuthAdmin>().eq(AuthAdmin::getEmail, email)
        );

        verifyCredentials(AccountType.ADMIN, email, request, admin == null ? null : admin.getPassword(),
                admin == null ? null : admin.getStatus());

        AuthAdmin updateEntity = new AuthAdmin();
        updateEntity.setLastLoginTime(LocalDateTime.now());
        authAdminMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<AuthAdmin>().eq(AuthAdmin::getId, admin.getId())
        );

        return issueTokenResponse(
                StpKit.ADMIN,
                AccountType.ADMIN.getCode(),
                admin.getId(),
                admin.getEmail(),
                admin.getNickname(),
                admin.getAvatar()
        );
    }

    @Override
    public LoginResponse loginUser(EmailLoginRequest request) {
        validateLoginRequest(request);
        String email = verifyCodeService.normalizeEmail(request.getEmail());
        if (request.getLoginMethod() == LoginMethod.PASSWORD || properties.getCaptcha().resolveEmailCodeLoginRequired()) {
            captchaService.verifyRequiredTicket(
                    CaptchaScene.USER_LOGIN,
                    AccountType.USER,
                    email,
                    request.getCaptchaToken()
            );
        }
        AuthUser user = authUserMapper.selectOne(
                new LambdaQueryWrapper<AuthUser>().eq(AuthUser::getEmail, email)
        );

        verifyCredentials(AccountType.USER, email, request, user == null ? null : user.getPassword(),
                user == null ? null : user.getStatus());

        AuthUser updateEntity = new AuthUser();
        updateEntity.setLastLoginTime(LocalDateTime.now());
        authUserMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<AuthUser>().eq(AuthUser::getId, user.getId())
        );

        return issueTokenResponse(
                StpKit.USER,
                AccountType.USER.getCode(),
                user.getId(),
                user.getEmail(),
                user.getNickname(),
                user.getAvatar()
        );
    }

    @Override
    public void logout(AccountType accountType) {
        StpLogic stpLogic = StpKit.resolveByAccountType(accountType.getCode());
        stpLogic.logout();
    }

    @Override
    public AdminProfileVO getCurrentAdminProfile() {
        Long adminId = StpKit.ADMIN.getLoginIdAsLong();
        AuthAdmin admin = authAdminMapper.selectById(adminId);
        if (admin == null) {
            throw new AuthException(ResultCode.AUTH_ACCOUNT_NOT_FOUND);
        }
        AuthPermissionCacheService.AccountAuthSnapshot snapshot =
                permissionCacheService.refreshAccountAuthCache(AccountType.ADMIN.getCode(), adminId);
        AdminProfileVO profile = authConverter.toAdminProfileVO(admin);
        profile.setRoles(snapshot.roles());
        profile.setPermissions(snapshot.permissions());
        profile.setMenus(permissionCacheService.buildMenuTree(AccountType.ADMIN.getCode(), adminId));
        return profile;
    }

    @Override
    public UserProfileVO getCurrentUserProfile() {
        Long userId = StpKit.USER.getLoginIdAsLong();
        AuthUser user = authUserMapper.selectById(userId);
        if (user == null) {
            throw new AuthException(ResultCode.AUTH_ACCOUNT_NOT_FOUND);
        }
        AuthPermissionCacheService.AccountAuthSnapshot snapshot =
                permissionCacheService.refreshAccountAuthCache(AccountType.USER.getCode(), userId);
        UserProfileVO profile = authConverter.toUserProfileVO(user);
        profile.setRoles(snapshot.roles());
        profile.setPermissions(snapshot.permissions());
        return profile;
    }

    @Override
    public void changeAdminPassword(ChangePasswordRequest request) {
        Long adminId = StpKit.ADMIN.getLoginIdAsLong();
        AuthAdmin admin = authAdminMapper.selectById(adminId);
        if (admin == null) {
            throw new AuthException(ResultCode.AUTH_ACCOUNT_NOT_FOUND);
        }
        if (!passwordEncoder.matches(request.getOldPassword(), admin.getPassword())) {
            throw new AuthException(ResultCode.AUTH_OLD_PASSWORD_INCORRECT);
        }
        AuthAdmin updateEntity = new AuthAdmin();
        updateEntity.setPassword(passwordEncoder.encode(request.getNewPassword()));
        authAdminMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<AuthAdmin>().eq(AuthAdmin::getId, adminId)
        );
    }

    @Override
    public void changeUserPassword(ChangePasswordRequest request) {
        Long userId = StpKit.USER.getLoginIdAsLong();
        AuthUser user = authUserMapper.selectById(userId);
        if (user == null) {
            throw new AuthException(ResultCode.AUTH_ACCOUNT_NOT_FOUND);
        }
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new AuthException(ResultCode.AUTH_OLD_PASSWORD_INCORRECT);
        }
        AuthUser updateEntity = new AuthUser();
        updateEntity.setPassword(passwordEncoder.encode(request.getNewPassword()));
        authUserMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<AuthUser>().eq(AuthUser::getId, userId)
        );
    }

    @Override
    public String updateAdminAvatar(MultipartFile file) {
        Long adminId = StpKit.ADMIN.getLoginIdAsLong();
        AuthAdmin admin = authAdminMapper.selectById(adminId);
        if (admin == null) {
            throw new AuthException(ResultCode.AUTH_ACCOUNT_NOT_FOUND);
        }
        String avatarUrl = validateAndUploadAvatar(file, AuthConstants.ADMIN_AVATAR_OSS_DIR);
        AuthAdmin updateEntity = new AuthAdmin();
        updateEntity.setAvatar(avatarUrl);
        authAdminMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<AuthAdmin>().eq(AuthAdmin::getId, adminId)
        );
        return avatarUrl;
    }

    @Override
    public String updateUserAvatar(MultipartFile file) {
        Long userId = StpKit.USER.getLoginIdAsLong();
        AuthUser user = authUserMapper.selectById(userId);
        if (user == null) {
            throw new AuthException(ResultCode.AUTH_ACCOUNT_NOT_FOUND);
        }
        String avatarUrl = validateAndUploadAvatar(file, AuthConstants.USER_AVATAR_OSS_DIR);
        AuthUser updateEntity = new AuthUser();
        updateEntity.setAvatar(avatarUrl);
        authUserMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<AuthUser>().eq(AuthUser::getId, userId)
        );
        return avatarUrl;
    }

    private String validateAndUploadAvatar(MultipartFile file, String directory) {
        if (file == null || file.isEmpty()) {
            throw new AuthException(ResultCode.INVALID_PARAMETER);
        }
        if (file.getSize() > properties.resolveAvatarMaxSizeBytes()) {
            throw new AuthException(ResultCode.CONTENT_TOO_LARGE);
        }
        try {
            FileTypeCheckUtil.validateFileType(file, FileType.IMAGE);
        } catch (OssException ex) {
            throw new AuthException(ResultCode.AUTH_AVATAR_INVALID);
        }
        return ossFileUtil.upload(file, directory);
    }

    private void validateLoginRequest(EmailLoginRequest request) {
        if (request.getLoginMethod() == LoginMethod.PASSWORD && !StringUtils.hasText(request.getPassword())) {
            throw new AuthException(ResultCode.INVALID_PARAMETER);
        }
        if (request.getLoginMethod() == LoginMethod.EMAIL_CODE && !StringUtils.hasText(request.getVerifyCode())) {
            throw new AuthException(ResultCode.INVALID_PARAMETER);
        }
    }

    private void verifyCredentials(AccountType accountType, String email, EmailLoginRequest request,
                                    String passwordHash, Integer status) {
        if (request.getLoginMethod() == LoginMethod.PASSWORD) {
            String failKey = AuthCacheConstants.buildPasswordFailKey(accountType.getCode(), email);
            Long failCount = redisService.getCacheObject(failKey, Long.class);
            if (failCount != null && failCount >= properties.getPasswordMaxFailCount()) {
                throw new AuthException(ResultCode.AUTH_ACCOUNT_LOCKED);
            }
            if (passwordHash == null || !passwordEncoder.matches(request.getPassword(), passwordHash)) {
                long currentFails = redisService.increment(failKey, 1L);
                if (currentFails == 1L) {
                    redisService.expire(failKey, properties.getPasswordLockSeconds(), TimeUnit.SECONDS);
                }
                captchaService.recordPasswordLoginFailure(accountType);
                throw new AuthException(ResultCode.AUTH_INVALID_CREDENTIALS);
            }
            if (!Integer.valueOf(EnableStatus.ENABLED.getCode()).equals(status)) {
                throw new AuthException(ResultCode.AUTH_ACCOUNT_DISABLED);
            }
            redisService.delete(failKey);
            return;
        }

        if (passwordHash == null) {
            throw new AuthException(ResultCode.AUTH_ACCOUNT_NOT_FOUND);
        }
        if (!Integer.valueOf(EnableStatus.ENABLED.getCode()).equals(status)) {
            throw new AuthException(ResultCode.AUTH_ACCOUNT_DISABLED);
        }
        verifyCodeService.verifyAndConsume(accountType, VerifyCodeScene.LOGIN, email, request.getVerifyCode());
    }

    private LoginResponse issueTokenResponse(StpLogic stpLogic, String accountType, Long accountId,
                                                String email, String nickname, String avatar) {
        stpLogic.login(accountId);
        StpKit.syncOperatorSnapshot(stpLogic, accountId, email, nickname, true);
        SaTokenInfo tokenInfo = stpLogic.getTokenInfo();
        AuthPermissionCacheService.AccountAuthSnapshot snapshot =
                permissionCacheService.refreshAccountAuthCache(accountType, accountId);

        LoginResponse response = new LoginResponse();
        response.setTokenName(tokenInfo.getTokenName());
        response.setTokenPrefix(stpLogic.getConfigOrGlobal().getTokenPrefix());
        response.setTokenValue(tokenInfo.getTokenValue());
        response.setTokenTimeout(tokenInfo.getTokenTimeout());
        response.setAccountType(accountType);
        response.setAccountId(accountId);
        response.setEmail(email);
        response.setNickname(nickname);
        response.setAvatar(avatar);
        response.setRoles(snapshot.roles());
        response.setPermissions(snapshot.permissions());
        return response;
    }

    private String resolveNickname(String nickname, String email) {
        if (StringUtils.hasText(nickname)) {
            return nickname.trim();
        }
        int atIndex = email.indexOf(EMAIL_AT_SYMBOL);
        return atIndex > 0 ? email.substring(0, atIndex) : email;
    }
}
