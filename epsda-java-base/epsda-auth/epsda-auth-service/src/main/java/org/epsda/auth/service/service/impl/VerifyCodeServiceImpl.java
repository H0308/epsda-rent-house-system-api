package org.epsda.auth.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.constants.AuthCacheConstants;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.api.dto.SendEmailCodeRequest;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.enums.CaptchaScene;
import org.epsda.auth.api.enums.EnableStatus;
import org.epsda.auth.api.enums.VerifyCodeScene;
import org.epsda.auth.service.config.AuthServiceProperties;
import org.epsda.auth.service.entity.AuthAdmin;
import org.epsda.auth.service.entity.AuthUser;
import org.epsda.auth.service.mapper.AuthAdminMapper;
import org.epsda.auth.service.mapper.AuthUserMapper;
import org.epsda.auth.service.service.CaptchaService;
import org.epsda.auth.service.service.SystemParamService;
import org.epsda.auth.service.service.VerifyCodeService;
import org.epsda.common.bizexception.exception.AuthException;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.mail.service.MailService;
import org.epsda.common.redis.service.RedisService;
import org.epsda.system.api.constants.SystemParamKeys;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Created with IntelliJ IDEA.
 * Description: 邮箱验证码生成、限流、异步发信与一次性核销服务实现
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:40
 * Package Name: org.epsda.auth.service.service.impl
 * Project Name: epsda-java-base
 */
@Service
@RequiredArgsConstructor
public class VerifyCodeServiceImpl implements VerifyCodeService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final AuthAdminMapper authAdminMapper;
    private final AuthUserMapper authUserMapper;
    private final RedisService redisService;
    private final ObjectProvider<MailService> mailServiceProvider;
    private final AuthServiceProperties properties;
    private final CaptchaService captchaService;
    private final SystemParamService systemParamService;

    @Override
    public void sendEmailCode(SendEmailCodeRequest request) {
        AccountType accountType = request.getAccountType();
        VerifyCodeScene scene = request.getScene();
        String email = normalizeEmail(request.getEmail());

        // 注册已关闭时在人机验证前拦截，避免消耗验证票据与发送邮件
        if (accountType == AccountType.USER && scene == VerifyCodeScene.REGISTER
                && !systemParamService.isUserRegisterEnabled()) {
            throw new AuthException(ResultCode.AUTH_REGISTER_DISABLED);
        }

        captchaService.verifyRequiredTicket(
                CaptchaScene.SEND_EMAIL_CODE,
                accountType,
                email,
                request.getCaptchaToken()
        );

        validateBusinessPrecondition(accountType, scene, email);

        String cooldownKey = AuthCacheConstants.buildVerifyCodeCooldownKey(accountType.getCode(), scene.getCode(), email);
        boolean acquired = redisService.setCacheObjectIfAbsent(
                cooldownKey,
                AuthCacheConstants.COOLDOWN_MARKER,
                properties.getVerifyCodeCooldownSeconds(),
                TimeUnit.SECONDS
        );
        if (!acquired) {
            throw new AuthException(ResultCode.AUTH_VERIFY_CODE_TOO_FREQUENT);
        }

        String dailyKey = AuthCacheConstants.buildVerifyCodeDailyKey(email, LocalDate.now());
        long dailyCount = redisService.increment(dailyKey, 1L);
        if (dailyCount == 1L) {
            long secondsUntilMidnight = Math.max(1L, Duration.between(
                    LocalDateTime.now(),
                    LocalDate.now().plusDays(1L).atStartOfDay()
            ).getSeconds());
            redisService.expire(dailyKey, secondsUntilMidnight, TimeUnit.SECONDS);
        }
        if (dailyCount > properties.getVerifyCodeDailyLimit()) {
            throw new AuthException(ResultCode.AUTH_VERIFY_CODE_DAILY_LIMIT);
        }

        String code = generateVerifyCode();
        String codeKey = AuthCacheConstants.buildVerifyCodeKey(accountType.getCode(), scene.getCode(), email);
        String attemptKey = AuthCacheConstants.buildVerifyCodeAttemptKey(accountType.getCode(), scene.getCode(), email);

        redisService.setCacheObject(codeKey, code, properties.getVerifyCodeExpireSeconds(), TimeUnit.SECONDS);
        redisService.delete(attemptKey);

        MailService mailService = mailServiceProvider.getIfAvailable();
        if (mailService == null) {
            redisService.delete(List.of(codeKey, cooldownKey));
            throw new IllegalStateException("未启用邮件发送服务，请检查 epsda.mail.enabled 配置");
        }

        long expireMinutes = Math.max(1L, properties.getVerifyCodeExpireSeconds() / AuthConstants.SECONDS_PER_MINUTE);
        SystemParamService.MailTemplate mailTemplate = systemParamService.getMailTemplate(
                SystemParamKeys.MAIL_VERIFY_CODE_TEMPLATE,
                AuthConstants.DEFAULT_MAIL_VERIFY_CODE_TEMPLATE,
                AuthConstants.MAIL_VAR_CODE
        );
        String subject = String.format(AuthConstants.MAIL_SUBJECT_FORMAT, mailTemplate.siteName(), scene.getTitle());
        String content = mailTemplate.render(Map.of(
                AuthConstants.MAIL_VAR_SCENE, scene.getTitle(),
                AuthConstants.MAIL_VAR_CODE, code,
                AuthConstants.MAIL_VAR_MINUTES, String.valueOf(expireMinutes)
        ));
        mailService.sendText(email, subject, content);
    }

    @Override
    public void verifyAndConsume(AccountType accountType, VerifyCodeScene scene, String rawEmail, String inputCode) {
        String email = normalizeEmail(rawEmail);
        String codeKey = AuthCacheConstants.buildVerifyCodeKey(accountType.getCode(), scene.getCode(), email);
        String attemptKey = AuthCacheConstants.buildVerifyCodeAttemptKey(accountType.getCode(), scene.getCode(), email);

        String cachedCode = redisService.getCacheObject(codeKey, String.class);
        if (cachedCode == null || inputCode == null) {
            throw new AuthException(ResultCode.AUTH_VERIFY_CODE_INVALID);
        }

        boolean matched = MessageDigest.isEqual(
                cachedCode.getBytes(StandardCharsets.UTF_8),
                inputCode.trim().getBytes(StandardCharsets.UTF_8)
        );
        if (!matched) {
            long attempts = redisService.increment(attemptKey, 1L);
            if (attempts == 1L) {
                long remainSeconds = redisService.getExpire(codeKey, TimeUnit.SECONDS);
                long ttl = remainSeconds > 0 ? remainSeconds : properties.getVerifyCodeExpireSeconds();
                redisService.expire(attemptKey, ttl, TimeUnit.SECONDS);
            }
            if (attempts >= properties.getVerifyCodeMaxAttempts()) {
                redisService.delete(List.of(codeKey, attemptKey));
            }
            throw new AuthException(ResultCode.AUTH_VERIFY_CODE_INVALID);
        }

        boolean consumed = redisService.compareAndDelete(codeKey, cachedCode);
        if (!consumed) {
            throw new AuthException(ResultCode.AUTH_VERIFY_CODE_INVALID);
        }
        redisService.delete(attemptKey);
    }

    @Override
    public String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    private void validateBusinessPrecondition(AccountType accountType, VerifyCodeScene scene, String email) {
        if (accountType == AccountType.ADMIN
                && (scene == VerifyCodeScene.REGISTER || scene == VerifyCodeScene.RESET_PASSWORD)) {
            throw new AuthException(ResultCode.INVALID_PARAMETER);
        }

        if (accountType == AccountType.USER && scene == VerifyCodeScene.REGISTER) {
            Long count = authUserMapper.selectCount(
                    new LambdaQueryWrapper<AuthUser>().eq(AuthUser::getEmail, email)
            );
            if (count != null && count > 0L) {
                throw new AuthException(ResultCode.AUTH_EMAIL_ALREADY_EXISTS);
            }
            return;
        }

        if (accountType == AccountType.ADMIN) {
            AuthAdmin admin = authAdminMapper.selectOne(
                    new LambdaQueryWrapper<AuthAdmin>()
                            .select(AuthAdmin::getId, AuthAdmin::getStatus)
                            .eq(AuthAdmin::getEmail, email)
            );
            if (admin == null) {
                throw new AuthException(ResultCode.AUTH_ACCOUNT_NOT_FOUND);
            }
            if (!Integer.valueOf(EnableStatus.ENABLED.getCode()).equals(admin.getStatus())) {
                throw new AuthException(ResultCode.AUTH_ACCOUNT_DISABLED);
            }
            return;
        }

        AuthUser user = authUserMapper.selectOne(
                new LambdaQueryWrapper<AuthUser>()
                        .select(AuthUser::getId, AuthUser::getStatus)
                        .eq(AuthUser::getEmail, email)
        );
        if (user == null) {
            throw new AuthException(ResultCode.AUTH_ACCOUNT_NOT_FOUND);
        }
        if (!Integer.valueOf(EnableStatus.ENABLED.getCode()).equals(user.getStatus())) {
            throw new AuthException(ResultCode.AUTH_ACCOUNT_DISABLED);
        }
    }

    private String generateVerifyCode() {
        return String.format(AuthConstants.VERIFY_CODE_FORMAT, SECURE_RANDOM.nextInt(AuthConstants.VERIFY_CODE_BOUND));
    }
}
