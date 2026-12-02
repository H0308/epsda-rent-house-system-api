package org.epsda.auth.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.epsda.auth.api.enums.CaptchaType;

/**
 * Created with IntelliJ IDEA.
 * Description: 人机安全验证挑战响应结果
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
@Schema(description = "人机安全验证挑战响应")
public class CaptchaChallengeVO {

    @Schema(description = "挑战唯一标识")
    private String captchaId;

    @Schema(description = "验证码形态")
    private CaptchaType captchaType;

    @Schema(description = "带缺口背景图 Base64 Data URL")
    private String backgroundImage;

    @Schema(description = "滑块拼图图片 Base64 Data URL")
    private String templateImage;

    @Schema(description = "背景图原始宽度（像素）")
    private Integer backgroundImageWidth;

    @Schema(description = "背景图原始高度（像素）")
    private Integer backgroundImageHeight;

    @Schema(description = "滑块图原始宽度（像素）")
    private Integer templateImageWidth;

    @Schema(description = "滑块图原始高度（像素）")
    private Integer templateImageHeight;

    @Schema(description = "挑战有效期（秒）")
    private Long expireSeconds;
}
