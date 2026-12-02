package org.epsda.auth.service.captcha;

import cloud.tianai.captcha.application.ImageCaptchaApplication;
import cloud.tianai.captcha.application.vo.ImageCaptchaVO;
import cloud.tianai.captcha.common.constant.CaptchaTypeConstant;
import cloud.tianai.captcha.common.response.ApiResponse;
import cloud.tianai.captcha.validator.common.model.dto.ImageCaptchaTrack;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.dto.CaptchaTrackPoint;
import org.epsda.auth.api.dto.CaptchaVerifyRequest;
import org.epsda.auth.api.enums.CaptchaType;
import org.epsda.auth.api.vo.CaptchaChallengeVO;
import org.epsda.auth.service.config.AuthServiceProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Created with IntelliJ IDEA.
 * Description: 基于 tianai-captcha 的滑动拼图人机验证提供者实现
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 11:39
 * Package Name: org.epsda.auth.service.captcha
 * Project Name: epsda-java-base
 */
@Component
@RequiredArgsConstructor
public class TianaiSliderCaptchaProvider implements CaptchaProvider {

    private final ImageCaptchaApplication imageCaptchaApplication;
    private final AuthServiceProperties properties;

    @Override
    public CaptchaType supportedType() {
        return CaptchaType.SLIDER;
    }

    @Override
    public CaptchaChallengeVO generateChallenge() {
        ApiResponse<ImageCaptchaVO> response = imageCaptchaApplication.generateCaptcha(CaptchaTypeConstant.SLIDER);
        if (response == null || !response.isSuccess() || response.getData() == null) {
            throw new IllegalStateException("生成滑动拼图验证码失败");
        }
        ImageCaptchaVO vo = response.getData();
        return CaptchaChallengeVO.builder()
                .captchaId(vo.getId())
                .captchaType(CaptchaType.SLIDER)
                .backgroundImage(vo.getBackgroundImage())
                .templateImage(vo.getTemplateImage())
                .backgroundImageWidth(vo.getBackgroundImageWidth())
                .backgroundImageHeight(vo.getBackgroundImageHeight())
                .templateImageWidth(vo.getTemplateImageWidth())
                .templateImageHeight(vo.getTemplateImageHeight())
                .expireSeconds(properties.getCaptcha().resolveChallengeExpireSeconds())
                .build();
    }

    @Override
    public boolean verifyChallenge(CaptchaVerifyRequest request) {
        ImageCaptchaTrack track = new ImageCaptchaTrack();
        track.setBgImageWidth(request.getBgImageWidth());
        track.setBgImageHeight(request.getBgImageHeight());
        track.setTemplateImageWidth(request.getTemplateImageWidth());
        track.setTemplateImageHeight(request.getTemplateImageHeight());
        track.setStartTime(request.getStartTime());
        track.setStopTime(request.getStopTime());

        List<CaptchaTrackPoint> sourcePoints = request.getTrackList();
        List<ImageCaptchaTrack.Track> targetPoints = new ArrayList<>(sourcePoints.size());
        for (CaptchaTrackPoint point : sourcePoints) {
            targetPoints.add(new ImageCaptchaTrack.Track(
                    point.getX(),
                    point.getY(),
                    point.getT(),
                    point.getType().trim().toUpperCase(Locale.ROOT)
            ));
        }
        track.setTrackList(targetPoints);

        try {
            ApiResponse<?> matchResult = imageCaptchaApplication.matching(request.getCaptchaId(), track);
            return matchResult != null && matchResult.isSuccess();
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
