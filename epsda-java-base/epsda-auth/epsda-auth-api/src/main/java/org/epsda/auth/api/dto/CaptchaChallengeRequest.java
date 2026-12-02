package org.epsda.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.epsda.auth.api.enums.CaptchaScene;

/**
 * Created with IntelliJ IDEA.
 * Description: 获取人机安全验证挑战请求参数
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 11:32
 * Package Name: org.epsda.auth.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "获取人机安全验证挑战请求")
public class CaptchaChallengeRequest {

    @NotNull(message = "验证场景不能为空")
    @Schema(description = "安全验证业务场景", requiredMode = Schema.RequiredMode.REQUIRED)
    private CaptchaScene scene;
}
