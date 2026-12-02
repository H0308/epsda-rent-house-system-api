package org.epsda.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.api.enums.CaptchaScene;

/**
 * Created with IntelliJ IDEA.
 * Description: 人机安全验证策略查询请求参数
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 11:32
 * Package Name: org.epsda.auth.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "人机安全验证策略查询请求")
public class CaptchaPolicyRequest {

    @NotNull(message = "验证场景不能为空")
    @Schema(description = "安全验证业务场景", requiredMode = Schema.RequiredMode.REQUIRED)
    private CaptchaScene scene;

    @Email(message = "邮箱格式不正确")
    @Size(max = AuthConstants.EMAIL_MAX_LENGTH, message = "邮箱长度超出限制")
    @Schema(description = "待登录或发码邮箱（用于风险阶梯评估）", example = "user@example.com")
    private String email;
}
