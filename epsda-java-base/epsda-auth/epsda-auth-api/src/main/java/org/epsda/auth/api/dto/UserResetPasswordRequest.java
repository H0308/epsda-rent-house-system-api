package org.epsda.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.epsda.auth.api.constants.AuthConstants;

/**
 * Created with IntelliJ IDEA.
 * Description: 普通用户通过邮箱验证码自助重置密码请求参数
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 21:15
 * Package Name: org.epsda.auth.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "普通用户邮箱验证码重置密码请求")
public class UserResetPasswordRequest {

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Size(max = AuthConstants.EMAIL_MAX_LENGTH, message = "邮箱长度超出限制")
    @Schema(description = "待重置密码的普通用户邮箱", requiredMode = Schema.RequiredMode.REQUIRED, example = "user@example.com")
    private String email;

    @NotBlank(message = "邮箱验证码不能为空")
    @Size(min = AuthConstants.VERIFY_CODE_LENGTH, max = AuthConstants.VERIFY_CODE_LENGTH, message = "邮箱验证码长度不正确")
    @Schema(description = "6 位重置密码邮箱验证码（场景为 RESET_PASSWORD）", requiredMode = Schema.RequiredMode.REQUIRED, example = "123456")
    private String verifyCode;
}
