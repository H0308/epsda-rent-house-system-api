package org.epsda.auth.service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.constants.AuthApiPaths;
import org.epsda.auth.api.dto.CaptchaChallengeRequest;
import org.epsda.auth.api.dto.CaptchaPolicyRequest;
import org.epsda.auth.api.dto.CaptchaVerifyRequest;
import org.epsda.auth.api.vo.CaptchaChallengeVO;
import org.epsda.auth.api.vo.CaptchaPolicyVO;
import org.epsda.auth.api.vo.CaptchaVerifyVO;
import org.epsda.auth.service.service.CaptchaService;
import org.epsda.common.domain.response.ResultWrapper;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created with IntelliJ IDEA.
 * Description: 公开人机安全验证接口（策略查询、滑动拼图挑战签发与行为轨迹核验）
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 11:45
 * Package Name: org.epsda.auth.service.controller
 * Project Name: epsda-java-base
 */
@Tag(name = "安全验证接口", description = "滑动拼图行为验证码策略查询、挑战获取与轨迹核验")
@SecurityRequirements
@RestController
@RequestMapping(AuthApiPaths.PUBLIC_CAPTCHA_BASE)
@RequiredArgsConstructor
public class AuthCaptchaController {

    private final CaptchaService captchaService;

    @Operation(summary = "查询人机安全验证策略", description = "按业务场景与当前账号/IP 风险状态返回是否必须先完成安全验证")
    @PostMapping("/policy")
    public ResultWrapper<CaptchaPolicyVO> queryPolicy(@Valid @RequestBody CaptchaPolicyRequest request) {
        return ResultWrapper.success(captchaService.queryPolicy(request));
    }

    @Operation(summary = "获取人机安全验证挑战", description = "生成滑动拼图背景图与滑块图，内置单 IP 频控")
    @PostMapping("/challenge")
    public ResultWrapper<CaptchaChallengeVO> generateChallenge(@Valid @RequestBody CaptchaChallengeRequest request) {
        return ResultWrapper.success(captchaService.generateChallenge(request));
    }

    @Operation(summary = "核验人机安全验证轨迹", description = "校验滑动拼图缺口位置与行为轨迹，通过后签发一次性票据")
    @PostMapping("/verify")
    public ResultWrapper<CaptchaVerifyVO> verifyChallenge(@Valid @RequestBody CaptchaVerifyRequest request) {
        return ResultWrapper.success(captchaService.verifyChallenge(request));
    }
}
