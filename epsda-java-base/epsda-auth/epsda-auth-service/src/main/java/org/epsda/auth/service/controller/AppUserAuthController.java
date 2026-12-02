package org.epsda.auth.service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.epsda.auth.api.constants.AuthApiPaths;
import org.epsda.auth.api.dto.ChangePasswordRequest;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.vo.UserProfileVO;
import org.epsda.auth.service.service.AuthService;
import org.epsda.common.domain.response.ResultWrapper;
import org.epsda.common.idempotent.annotation.Idempotent;
import org.epsda.common.operlog.annotation.OperLog;
import org.epsda.common.operlog.enums.OperType;
import org.epsda.common.security.annotation.SaUserCheckLogin;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.concurrent.TimeUnit;

/**
 * Created with IntelliJ IDEA.
 * Description: 普通用户当前会话接口（登出、获取资料、修改密码）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:16
 * Package Name: org.epsda.auth.service.controller
 * Project Name: epsda-java-base
 */
@Tag(name = "普通用户会话接口", description = "当前登录普通用户登出、资料查询与密码修改")
@SaUserCheckLogin
@RestController
@RequestMapping(AuthApiPaths.APP_AUTH_BASE)
@RequiredArgsConstructor
public class AppUserAuthController {

    private static final String OPER_LOG_MODULE = "普通用户会话";

    private final AuthService authService;

    @Operation(summary = "普通用户退出登录")
    @OperLog(module = OPER_LOG_MODULE, type = OperType.LOGOUT)
    @PostMapping("/logout")
    public ResultWrapper<Void> logout() {
        authService.logout(AccountType.USER);
        return ResultWrapper.success();
    }

    @Operation(summary = "获取当前普通用户资料")
    @GetMapping("/me")
    public ResultWrapper<UserProfileVO> me() {
        return ResultWrapper.success(authService.getCurrentUserProfile());
    }

    @Operation(summary = "普通用户修改密码")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.UPDATE)
    @PutMapping("/password")
    public ResultWrapper<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changeUserPassword(request);
        return ResultWrapper.success();
    }

    @Operation(summary = "普通用户上传并修改头像")
    @Idempotent(interval = 5, timeUnit = TimeUnit.SECONDS)
    @OperLog(module = OPER_LOG_MODULE, type = OperType.UPLOAD)
    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResultWrapper<String> uploadAvatar(
            @Parameter(description = "头像图片文件（支持 jpg/jpeg/png/gif/bmp/webp，最大 5MB）", required = true)
            @RequestPart("file") MultipartFile file) {
        return ResultWrapper.success(authService.updateUserAvatar(file));
    }
}
