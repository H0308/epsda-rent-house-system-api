package org.epsda.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.enums.VerifyCodeScene;

/**
 * Created with IntelliJ IDEA.
 * Description: 发送邮箱验证码请求参数
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:58
 * Package Name: org.epsda.auth.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "发送邮箱验证码请求")
public class SendEmailCodeRequest {

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Size(max = AuthConstants.EMAIL_MAX_LENGTH, message = "邮箱长度超出限制")
    @Schema(description = "接收验证码的邮箱地址", requiredMode = Schema.RequiredMode.REQUIRED, example = "user@example.com")
    private String email;

    @NotNull(message = "账号类型不能为空")
    @Schema(description = "账号体系类型（ADMIN 管理员，USER 普通用户）", requiredMode = Schema.RequiredMode.REQUIRED)
    private AccountType accountType;

    @NotNull(message = "验证码场景不能为空")
    @Schema(description = "验证码业务场景（LOGIN 登录，REGISTER 注册，RESET_PASSWORD 重置密码）", requiredMode = Schema.RequiredMode.REQUIRED)
    private VerifyCodeScene scene;

    @Size(max = AuthConstants.CAPTCHA_TOKEN_MAX_LENGTH, message = "安全验证票据长度超出限制")
    @Schema(description = "人机安全验证一次性票据（根据验证策略必填）")
    private String captchaToken;
}
