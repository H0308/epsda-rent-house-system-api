package org.epsda.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.epsda.auth.api.constants.AuthConstants;

/**
 * Created with IntelliJ IDEA.
 * Description: 普通用户邮箱注册请求参数（强制同时校验邮箱验证码与密码）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:58
 * Package Name: org.epsda.auth.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "普通用户注册请求")
public class UserRegisterRequest {

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Size(max = AuthConstants.EMAIL_MAX_LENGTH, message = "邮箱长度超出限制")
    @Schema(description = "注册邮箱", requiredMode = Schema.RequiredMode.REQUIRED, example = "user@example.com")
    private String email;

    @NotBlank(message = "邮箱验证码不能为空")
    @Size(min = AuthConstants.VERIFY_CODE_LENGTH, max = AuthConstants.VERIFY_CODE_LENGTH, message = "验证码必须为 6 位数字")
    @Schema(description = "注册场景邮箱验证码", requiredMode = Schema.RequiredMode.REQUIRED, example = "123456")
    private String verifyCode;

    @NotBlank(message = "密码不能为空")
    @Size(min = AuthConstants.PASSWORD_MIN_LENGTH, max = AuthConstants.PASSWORD_MAX_LENGTH, message = "密码长度需在 8 到 64 位之间")
    @Schema(description = "登录密码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @Size(max = AuthConstants.NICKNAME_MAX_LENGTH, message = "昵称长度超出限制")
    @Schema(description = "用户昵称（可选，默认取邮箱前缀）")
    private String nickname;
}
