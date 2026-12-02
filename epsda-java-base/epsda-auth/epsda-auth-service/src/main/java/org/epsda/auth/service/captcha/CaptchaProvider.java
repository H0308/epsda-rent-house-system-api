package org.epsda.auth.service.captcha;

import org.epsda.auth.api.dto.CaptchaVerifyRequest;
import org.epsda.auth.api.enums.CaptchaType;
import org.epsda.auth.api.vo.CaptchaChallengeVO;

/**
 * Created with IntelliJ IDEA.
 * Description: 可插拔人机安全验证提供者策略接口
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 11:35
 * Package Name: org.epsda.auth.service.captcha
 * Project Name: epsda-java-base
 */
public interface CaptchaProvider {

    /**
     * 获取当前提供者支持的验证码形态
     *
     * @return 验证码形态枚举
     */
    CaptchaType supportedType();

    /**
     * 生成一次新的人机验证挑战
     *
     * @return 挑战渲染信息
     */
    CaptchaChallengeVO generateChallenge();

    /**
     * 核验用户提交的人机验证作答或轨迹
     *
     * @param request 核验请求
     * @return 核验通过返回 {@code true}，否则返回 {@code false}
     */
    boolean verifyChallenge(CaptchaVerifyRequest request);
}
