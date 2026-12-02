package org.epsda.auth.service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.constants.AuthApiPaths;
import org.epsda.auth.api.dto.EmailLoginRequest;
import org.epsda.auth.api.dto.SendEmailCodeRequest;
import org.epsda.auth.api.dto.UserRegisterRequest;
import org.epsda.auth.api.dto.UserResetPasswordRequest;
import org.epsda.auth.api.vo.LoginResponse;
import org.epsda.auth.service.service.AuthService;
import org.epsda.auth.service.service.VerifyCodeService;
import org.epsda.common.domain.response.ResultWrapper;
import org.epsda.common.idempotent.annotation.Idempotent;
import org.epsda.common.operlog.annotation.OperLog;
import org.epsda.common.operlog.enums.OperType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created with IntelliJ IDEA.
 * Description: 公开认证接口（邮箱验证码、普通用户注册、管理员与普通用户登录）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:16
 * Package Name: org.epsda.auth.service.controller
 * Project Name: epsda-java-base
 */
@Tag(name = "公开认证接口", description = "邮箱验证码发送、普通用户注册与多端登录")
@SecurityRequirements
@RestController
@RequestMapping(AuthApiPaths.PUBLIC_BASE)
@RequiredArgsConstructor
public class AuthPublicController {

    private static final String OPER_LOG_MODULE = "账号认证";

    private final VerifyCodeService verifyCodeService;
    private final AuthService authService;

    @Operation(summary = "发送邮箱验证码", description = "支持登录、注册与重置密码场景，内置冷却期与单日发送次数控制")
    @OperLog(module = OPER_LOG_MODULE, type = OperType.OTHER)
    @PostMapping("/email/code")
    public ResultWrapper<Void> sendEmailCode(@Valid @RequestBody SendEmailCodeRequest request) {
        verifyCodeService.sendEmailCode(request);
        return ResultWrapper.success();
    }

    @Operation(summary = "普通用户注册", description = "需同时校验邮箱、注册场景验证码与登录密码")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.REGISTER)
    @PostMapping("/user/register")
    public ResultWrapper<Void> registerUser(@Valid @RequestBody UserRegisterRequest request) {
        authService.registerUser(request);
        return ResultWrapper.success();
    }

    @Operation(summary = "管理员登录", description = "支持邮箱 + 密码或邮箱 + 验证码登录，签发管理员体系 JWT")
    @OperLog(module = OPER_LOG_MODULE, type = OperType.LOGIN)
    @PostMapping("/admin/login")
    public ResultWrapper<LoginResponse> loginAdmin(@Valid @RequestBody EmailLoginRequest request) {
        return ResultWrapper.success(authService.loginAdmin(request));
    }

    @Operation(summary = "普通用户登录", description = "支持邮箱 + 密码或邮箱 + 验证码登录，签发普通用户体系 JWT")
    @OperLog(module = OPER_LOG_MODULE, type = OperType.LOGIN)
    @PostMapping("/user/login")
    public ResultWrapper<LoginResponse> loginUser(@Valid @RequestBody EmailLoginRequest request) {
        return ResultWrapper.success(authService.loginUser(request));
    }

    @Operation(summary = "普通用户邮箱验证码重置密码", description = "校验 RESET_PASSWORD 邮箱验证码后生成随机字母与数字组合密码并发送至用户邮箱，同时使旧会话失效")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.UPDATE)
    @PostMapping("/user/password/reset")
    public ResultWrapper<Void> resetUserPassword(@Valid @RequestBody UserResetPasswordRequest request) {
        authService.resetUserPassword(request);
        return ResultWrapper.success();
    }
}
