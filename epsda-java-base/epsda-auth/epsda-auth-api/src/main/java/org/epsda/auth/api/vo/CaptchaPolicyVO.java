package org.epsda.auth.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.epsda.auth.api.enums.CaptchaMode;
import org.epsda.auth.api.enums.CaptchaType;

/**
 * Created with IntelliJ IDEA.
 * Description: 人机安全验证策略响应结果
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 11:32
 * Package Name: org.epsda.auth.api.vo
 * Project Name: epsda-java-base
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "人机安全验证策略响应")
public class CaptchaPolicyVO {

    @Schema(description = "当前请求是否必须先完成人机安全验证")
    private Boolean required;

    @Schema(description = "当前场景配置的触发模式")
    private CaptchaMode mode;

    @Schema(description = "当前启用的验证码形态")
    private CaptchaType captchaType;
}
