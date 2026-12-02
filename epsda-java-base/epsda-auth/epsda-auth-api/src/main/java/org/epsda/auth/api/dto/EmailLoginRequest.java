package org.epsda.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.api.enums.LoginMethod;

/**
 * Created with IntelliJ IDEA.
 * Description: 邮箱登录请求参数（支持密码或验证码两种方式）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:58
 * Package Name: org.epsda.auth.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "邮箱登录请求")
public class EmailLoginRequest {

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Size(max = AuthConstants.EMAIL_MAX_LENGTH, message = "邮箱长度超出限制")
    @Schema(description = "登录邮箱", requiredMode = Schema.RequiredMode.REQUIRED, example = "user@example.com")
    private String email;

    @NotNull(message = "登录方式不能为空")
    @Schema(description = "登录方式（PASSWORD 邮箱密码，EMAIL_CODE 邮箱验证码）", requiredMode = Schema.RequiredMode.REQUIRED)
    private LoginMethod loginMethod;

    @Size(min = AuthConstants.PASSWORD_MIN_LENGTH, max = AuthConstants.PASSWORD_MAX_LENGTH, message = "密码长度需在 8 到 64 位之间")
    @Schema(description = "登录密码（loginMethod 为 PASSWORD 时必填）")
    private String password;

    @Size(min = AuthConstants.VERIFY_CODE_LENGTH, max = AuthConstants.VERIFY_CODE_LENGTH, message = "验证码必须为 6 位数字")
    @Schema(description = "邮箱验证码（loginMethod 为 EMAIL_CODE 时必填）")
    private String verifyCode;

    @Size(max = AuthConstants.CAPTCHA_TOKEN_MAX_LENGTH, message = "安全验证票据长度超出限制")
    @Schema(description = "人机安全验证一次性票据（根据验证策略必填）")
    private String captchaToken;
}
