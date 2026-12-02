package org.epsda.auth.service.service.impl;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.constants.AuthCacheConstants;
import org.epsda.auth.api.dto.CaptchaChallengeRequest;
import org.epsda.auth.api.dto.CaptchaPolicyRequest;
import org.epsda.auth.api.dto.CaptchaVerifyRequest;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.enums.CaptchaMode;
import org.epsda.auth.api.enums.CaptchaScene;
import org.epsda.auth.api.enums.CaptchaType;
import org.epsda.auth.api.vo.CaptchaChallengeVO;
import org.epsda.auth.api.vo.CaptchaPolicyVO;
import org.epsda.auth.api.vo.CaptchaVerifyVO;
import org.epsda.auth.service.captcha.CaptchaProvider;
import org.epsda.auth.service.config.AuthServiceProperties;
import org.epsda.auth.service.service.CaptchaService;
import org.epsda.common.bizexception.exception.AuthException;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.operlog.support.ClientIpResolver;
import org.epsda.common.redis.service.RedisService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Created with IntelliJ IDEA.
 * Description: 人机安全验证策略评估、挑战签发、轨迹核验与票据消费服务实现
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 11:42
 * Package Name: org.epsda.auth.service.service.impl
 * Project Name: epsda-java-base
 */
@Service
@RequiredArgsConstructor
public class CaptchaServiceImpl implements CaptchaService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int TICKET_RANDOM_BYTES = 24;
    private static final String PAYLOAD_DELIMITER = "|";
    private static final String UNKNOWN_CLIENT_IP = "unknown";
    private static final String CHALLENGE_KEY_SEPARATOR = ":";

    private final List<CaptchaProvider> captchaProviders;
    private final RedisService redisService;
    private final AuthServiceProperties properties;

    private final Map<CaptchaType, CaptchaProvider> providerMap = new EnumMap<>(CaptchaType.class);

    @PostConstruct
    public void initProviders() {
        for (CaptchaProvider provider : captchaProviders) {
            providerMap.put(provider.supportedType(), provider);
        }
    }

    @Override
    public CaptchaPolicyVO queryPolicy(CaptchaPolicyRequest request) {
        CaptchaScene scene = request.getScene();
        CaptchaMode mode = resolveMode(scene);
        AccountType accountType = resolveAccountType(scene);
        String normalizedEmail = normalizeEmail(request.getEmail());
        boolean required = isCaptchaRequired(scene, mode, accountType, normalizedEmail);
        return CaptchaPolicyVO.builder()
                .required(required)
                .mode(mode)
                .captchaType(CaptchaType.SLIDER)
                .build();
    }

    @Override
    public CaptchaChallengeVO generateChallenge(CaptchaChallengeRequest request) {
        String clientIp = resolveClientIp();
        enforceChallengeRateLimit(clientIp);

        CaptchaProvider provider = resolveActiveProvider();
        CaptchaChallengeVO challenge = provider.generateChallenge();

        String metaKey = AuthCacheConstants.buildCaptchaChallengeMetaKey(challenge.getCaptchaId());
        redisService.setCacheObject(
                metaKey,
                request.getScene().name(),
                properties.getCaptcha().resolveChallengeExpireSeconds(),
                TimeUnit.SECONDS
        );
        return challenge;
    }

    @Override
    public CaptchaVerifyVO verifyChallenge(CaptchaVerifyRequest request) {
        String captchaId = request.getCaptchaId().trim();
        String metaKey = AuthCacheConstants.buildCaptchaChallengeMetaKey(captchaId);
        String cachedScene = redisService.getCacheObject(metaKey, String.class);
        if (cachedScene == null || !redisService.compareAndDelete(metaKey, cachedScene)
                || !request.getScene().name().equals(cachedScene)) {
            cleanupUnderlyingChallenge(captchaId);
            throw new AuthException(ResultCode.AUTH_CAPTCHA_INVALID);
        }

        CaptchaProvider provider = resolveActiveProvider();
        if (!provider.verifyChallenge(request)) {
            throw new AuthException(ResultCode.AUTH_CAPTCHA_INVALID);
        }

        String token = generateCaptchaToken();
        String clientIp = resolveClientIp();
        long ticketExpireSeconds = properties.getCaptcha().resolveTicketExpireSeconds();
        String ticketKey = AuthCacheConstants.buildCaptchaTicketKey(token);
        redisService.setCacheObject(
                ticketKey,
                buildTicketPayload(request.getScene(), clientIp),
                ticketExpireSeconds,
                TimeUnit.SECONDS
        );

        return CaptchaVerifyVO.builder()
                .captchaToken(token)
                .expireSeconds(ticketExpireSeconds)
                .build();
    }

    @Override
    public void verifyRequiredTicket(CaptchaScene scene, AccountType accountType,
                                     String normalizedEmail, String captchaToken) {
        if (!properties.getCaptcha().isCaptchaEnabled()) {
            return;
        }
        CaptchaMode mode = resolveMode(scene);
        boolean required = isCaptchaRequired(scene, mode, accountType, normalizedEmail);
        boolean hasToken = StringUtils.hasText(captchaToken);

        if (required && !hasToken) {
            throw new AuthException(ResultCode.AUTH_CAPTCHA_REQUIRED);
        }
        if (!hasToken) {
            return;
        }

        String trimmedToken = captchaToken.trim();
        String ticketKey = AuthCacheConstants.buildCaptchaTicketKey(trimmedToken);
        String cachedPayload = redisService.getCacheObject(ticketKey, String.class);
        String expectedPayload = buildTicketPayload(scene, resolveClientIp());

        if (cachedPayload == null || !MessageDigest.isEqual(
                cachedPayload.getBytes(StandardCharsets.UTF_8),
                expectedPayload.getBytes(StandardCharsets.UTF_8)
        )) {
            throw new AuthException(ResultCode.AUTH_CAPTCHA_INVALID);
        }
        if (!redisService.compareAndDelete(ticketKey, cachedPayload)) {
            throw new AuthException(ResultCode.AUTH_CAPTCHA_INVALID);
        }
    }

    @Override
    public void recordPasswordLoginFailure(AccountType accountType) {
        String ipFailKey = AuthCacheConstants.buildLoginIpFailKey(accountType.getCode(), resolveClientIp());
        long failCount = redisService.increment(ipFailKey, 1L);
        if (failCount == 1L) {
            redisService.expire(ipFailKey, properties.getCaptcha().resolveIpRiskWindowSeconds(), TimeUnit.SECONDS);
        }
    }

    private CaptchaMode resolveMode(CaptchaScene scene) {
        AuthServiceProperties.CaptchaProperties captcha = properties.getCaptcha();
        return switch (scene) {
            case ADMIN_LOGIN -> captcha.resolveAdminLoginMode();
            case USER_LOGIN -> captcha.resolveUserLoginMode();
            case SEND_EMAIL_CODE -> captcha.resolveSendEmailCodeMode();
        };
    }

    private AccountType resolveAccountType(CaptchaScene scene) {
        return scene == CaptchaScene.ADMIN_LOGIN ? AccountType.ADMIN : AccountType.USER;
    }

    private boolean isCaptchaRequired(CaptchaScene scene, CaptchaMode mode,
                                      AccountType accountType, String normalizedEmail) {
        if (!properties.getCaptcha().isCaptchaEnabled() || mode == CaptchaMode.DISABLED) {
            return false;
        }
        if (mode == CaptchaMode.ALWAYS) {
            return true;
        }
        if (scene == CaptchaScene.SEND_EMAIL_CODE) {
            return true;
        }
        AuthServiceProperties.CaptchaProperties captcha = properties.getCaptcha();
        if (StringUtils.hasText(normalizedEmail)) {
            String emailFailKey = AuthCacheConstants.buildPasswordFailKey(accountType.getCode(), normalizedEmail);
            Long emailFailCount = redisService.getCacheObject(emailFailKey, Long.class);
            if (emailFailCount != null && emailFailCount >= captcha.resolveUserRiskFailThreshold()) {
                return true;
            }
        }
        String ipFailKey = AuthCacheConstants.buildLoginIpFailKey(accountType.getCode(), resolveClientIp());
        Long ipFailCount = redisService.getCacheObject(ipFailKey, Long.class);
        return ipFailCount != null && ipFailCount >= captcha.resolveIpRiskFailThreshold();
    }

    private void enforceChallengeRateLimit(String clientIp) {
        String rateKey = AuthCacheConstants.buildCaptchaChallengeRateKey(clientIp);
        long count = redisService.increment(rateKey, 1L);
        if (count == 1L) {
            redisService.expire(
                    rateKey,
                    properties.getCaptcha().resolveChallengeRateWindowSeconds(),
                    TimeUnit.SECONDS
            );
        }
        if (count > properties.getCaptcha().resolveChallengeRateLimit()) {
            throw new AuthException(ResultCode.AUTH_CAPTCHA_TOO_FREQUENT);
        }
    }

    private void cleanupUnderlyingChallenge(String captchaId) {
        redisService.delete(AuthCacheConstants.CAPTCHA_CHALLENGE_PREFIX + CHALLENGE_KEY_SEPARATOR + captchaId);
    }

    private CaptchaProvider resolveActiveProvider() {
        CaptchaProvider provider = providerMap.get(CaptchaType.SLIDER);
        if (provider == null) {
            throw new IllegalStateException("未注册 SLIDER 人机验证提供者");
        }
        return provider;
    }

    private String resolveClientIp() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletAttributes) {
            HttpServletRequest request = servletAttributes.getRequest();
            String resolved = ClientIpResolver.resolve(request);
            if (StringUtils.hasText(resolved)) {
                return resolved;
            }
        }
        return UNKNOWN_CLIENT_IP;
    }

    private String buildTicketPayload(CaptchaScene scene, String clientIp) {
        return scene.name() + PAYLOAD_DELIMITER + clientIp;
    }

    private String generateCaptchaToken() {
        byte[] bytes = new byte[TICKET_RANDOM_BYTES];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
