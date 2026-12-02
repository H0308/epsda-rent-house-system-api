package org.epsda.auth.service.captcha;

import cloud.tianai.captcha.application.ImageCaptchaApplication;
import cloud.tianai.captcha.application.TACBuilder;
import cloud.tianai.captcha.cache.CacheStore;
import cloud.tianai.captcha.common.constant.CaptchaTypeConstant;
import cloud.tianai.captcha.generator.impl.MultiImageCaptchaGenerator;
import cloud.tianai.captcha.generator.impl.transform.Base64ImageTransform;
import cloud.tianai.captcha.resource.DefaultBuiltInResources;
import cloud.tianai.captcha.resource.ResourceProviders;
import cloud.tianai.captcha.resource.common.model.dto.Resource;
import cloud.tianai.captcha.resource.impl.DefaultImageCaptchaResourceManager;
import cloud.tianai.captcha.resource.impl.LocalMemoryResourceStore;
import cloud.tianai.captcha.validator.impl.BasicCaptchaTrackValidator;
import lombok.extern.slf4j.Slf4j;
import org.epsda.auth.api.constants.AuthCacheConstants;
import org.epsda.auth.service.config.AuthServiceProperties;
import org.epsda.common.redis.service.RedisService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Created with IntelliJ IDEA.
 * Description: tianai-captcha 滑动拼图验证码装配配置（基于 Redis 分布式缓存与可替换背景图源）
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 11:38
 * Package Name: org.epsda.auth.service.captcha
 * Project Name: epsda-java-base
 */
@Slf4j
@Configuration
public class CaptchaConfiguration {

    private static final String CLASSPATH_RESOURCE_TYPE = "classpath";
    private static final String CUSTOM_SLIDER_DIR_MARKER = "captcha/slider/";
    private static final String PROCEDURAL_THEME_PREFIX = "theme-";

    @Bean
    public RedisCaptchaCacheStore redisCaptchaCacheStore(RedisService redisService) {
        return new RedisCaptchaCacheStore(redisService);
    }

    @Bean(destroyMethod = "close")
    public ImageCaptchaApplication imageCaptchaApplication(CacheStore cacheStore,
                                                           AuthServiceProperties properties) {
        LocalMemoryResourceStore resourceStore = new LocalMemoryResourceStore();
        // 仅加载内置 SLIDER 滑块缺口模板，避免加载无用的旋转或字体包资源
        new DefaultBuiltInResources(DefaultBuiltInResources.PATH_PREFIX)
                .addDefaultTemplate(CaptchaTypeConstant.SLIDER, resourceStore);

        int customLoaded = registerCustomBackgroundResources(
                resourceStore,
                properties.getCaptcha().resolveCustomBackgroundPattern()
        );
        if (customLoaded == 0) {
            for (int i = 0; i < ProceduralSliderBackgroundProvider.THEME_COUNT; i++) {
                resourceStore.addResource(
                        CaptchaTypeConstant.SLIDER,
                        new Resource(ProceduralSliderBackgroundProvider.PROVIDER_TYPE, PROCEDURAL_THEME_PREFIX + i)
                );
            }
        }

        ResourceProviders resourceProviders = new ResourceProviders();
        resourceProviders.registerResourceProvider(new ProceduralSliderBackgroundProvider());

        DefaultImageCaptchaResourceManager resourceManager =
                new DefaultImageCaptchaResourceManager(resourceStore, resourceProviders);
        MultiImageCaptchaGenerator generator =
                new MultiImageCaptchaGenerator(resourceManager, new Base64ImageTransform());
        BasicCaptchaTrackValidator validator =
                new BasicCaptchaTrackValidator(properties.getCaptcha().resolveSliderTolerant());

        long challengeExpireMillis = TimeUnit.SECONDS.toMillis(
                properties.getCaptcha().resolveChallengeExpireSeconds()
        );

        return TACBuilder.builder()
                .setCacheStore(cacheStore)
                .setResourceStore(resourceStore)
                .setGenerator(generator)
                .setValidator(validator)
                .prefix(AuthCacheConstants.CAPTCHA_CHALLENGE_PREFIX)
                .expire(CaptchaTypeConstant.SLIDER, challengeExpireMillis)
                .build();
    }

    private int registerCustomBackgroundResources(LocalMemoryResourceStore resourceStore, String pattern) {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        try {
            org.springframework.core.io.Resource[] resources = resolver.getResources(pattern);
            int count = 0;
            for (org.springframework.core.io.Resource resource : resources) {
                if (!resource.exists() || !resource.isReadable()) {
                    continue;
                }
                String url = resource.getURL().toString();
                int idx = url.indexOf(CUSTOM_SLIDER_DIR_MARKER);
                if (idx < 0) {
                    continue;
                }
                String classpathLocation = url.substring(idx);
                resourceStore.addResource(
                        CaptchaTypeConstant.SLIDER,
                        new Resource(CLASSPATH_RESOURCE_TYPE, classpathLocation)
                );
                count++;
            }
            return count;
        } catch (IOException ex) {
            log.debug("未发现自定义滑块背景图（pattern={}），将回退至程序化背景图生成", pattern, ex);
            return 0;
        }
    }
}
