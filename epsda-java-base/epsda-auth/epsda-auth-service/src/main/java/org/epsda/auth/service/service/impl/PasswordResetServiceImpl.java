package org.epsda.auth.service.service.impl;

import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.constants.AuthCacheConstants;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.service.config.AuthServiceProperties;
import org.epsda.auth.service.service.PasswordResetService;
import org.epsda.auth.service.service.SystemParamService;
import org.epsda.auth.service.service.VerifyCodeService;
import org.epsda.common.bizexception.exception.AuthException;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.mail.service.MailService;
import org.epsda.common.redis.service.RedisService;
import org.epsda.system.api.constants.SystemParamKeys;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Created with IntelliJ IDEA.
 * Description: 随机密码生成、重置冷却防抖、邮件通知及登录锁定清理服务实现
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 21:15
 * Package Name: org.epsda.auth.service.service.impl
 * Project Name: epsda-java-base
 */
@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final ObjectProvider<MailService> mailServiceProvider;
    private final RedisService redisService;
    private final VerifyCodeService verifyCodeService;
    private final AuthServiceProperties properties;
    private final SystemParamService systemParamService;

    @Override
    public String generateRandomPassword() {
        int length = properties.resolveRandomPasswordLength();
        char[] chars = new char[length];
        chars[0] = pickRandomChar(AuthConstants.RANDOM_PASSWORD_UPPER_CHARS);
        chars[1] = pickRandomChar(AuthConstants.RANDOM_PASSWORD_LOWER_CHARS);
        chars[2] = pickRandomChar(AuthConstants.RANDOM_PASSWORD_DIGIT_CHARS);
        for (int i = 3; i < length; i++) {
            chars[i] = pickRandomChar(AuthConstants.RANDOM_PASSWORD_ALL_CHARS);
        }
        for (int i = length - 1; i > 0; i--) {
            int j = SECURE_RANDOM.nextInt(i + 1);
            char temp = chars[i];
            chars[i] = chars[j];
            chars[j] = temp;
        }
        return new String(chars);
    }

    @Override
    public void assertMailServiceAvailable() {
        if (mailServiceProvider.getIfAvailable() == null) {
            throw new IllegalStateException("未启用邮件发送服务，请检查 epsda.mail.enabled 配置");
        }
    }

    @Override
    public void acquireResetCooldown(AccountType accountType, Long accountId) {
        String cooldownKey = AuthCacheConstants.buildPasswordResetCooldownKey(accountType.getCode(), accountId);
        boolean acquired = redisService.setCacheObjectIfAbsent(
                cooldownKey,
                AuthCacheConstants.COOLDOWN_MARKER,
                properties.resolvePasswordResetCooldownSeconds(),
                TimeUnit.SECONDS
        );
        if (!acquired) {
            throw new AuthException(ResultCode.AUTH_PASSWORD_RESET_TOO_FREQUENT);
        }
    }

    @Override
    public void releaseResetCooldown(AccountType accountType, Long accountId) {
        String cooldownKey = AuthCacheConstants.buildPasswordResetCooldownKey(accountType.getCode(), accountId);
        redisService.delete(cooldownKey);
    }

    @Override
    public void sendResetPasswordMail(String email, String plainPassword, boolean byAdmin) {
        MailService mailService = mailServiceProvider.getIfAvailable();
        if (mailService == null) {
            throw new IllegalStateException("未启用邮件发送服务，请检查 epsda.mail.enabled 配置");
        }
        SystemParamService.MailTemplate mailTemplate = byAdmin
                ? systemParamService.getMailTemplate(
                        SystemParamKeys.MAIL_PASSWORD_RESET_BY_ADMIN_TEMPLATE,
                        AuthConstants.DEFAULT_MAIL_PASSWORD_RESET_BY_ADMIN_TEMPLATE,
                        AuthConstants.MAIL_VAR_PASSWORD)
                : systemParamService.getMailTemplate(
                        SystemParamKeys.MAIL_PASSWORD_RESET_BY_SELF_TEMPLATE,
                        AuthConstants.DEFAULT_MAIL_PASSWORD_RESET_BY_SELF_TEMPLATE,
                        AuthConstants.MAIL_VAR_PASSWORD);
        String content = mailTemplate.render(Map.of(AuthConstants.MAIL_VAR_PASSWORD, plainPassword));
        String subject = String.format(AuthConstants.MAIL_SUBJECT_FORMAT,
                mailTemplate.siteName(), AuthConstants.MAIL_PASSWORD_RESET_TITLE);
        mailService.sendText(email, subject, content);
    }

    @Override
    public void clearPasswordFailLock(AccountType accountType, String email) {
        String normalizedEmail = verifyCodeService.normalizeEmail(email);
        String failKey = AuthCacheConstants.buildPasswordFailKey(accountType.getCode(), normalizedEmail);
        redisService.delete(failKey);
    }

    private char pickRandomChar(String alphabet) {
        return alphabet.charAt(SECURE_RANDOM.nextInt(alphabet.length()));
    }
}
