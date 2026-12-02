package org.epsda.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.api.enums.CaptchaScene;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 人机安全验证轨迹提交核验请求参数
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 11:32
 * Package Name: org.epsda.auth.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "人机安全验证轨迹核验请求")
public class CaptchaVerifyRequest {

    @NotBlank(message = "挑战标识不能为空")
    @Size(max = AuthConstants.CAPTCHA_ID_MAX_LENGTH, message = "挑战标识长度超出限制")
    @Schema(description = "挑战唯一标识", requiredMode = Schema.RequiredMode.REQUIRED)
    private String captchaId;

    @NotNull(message = "验证场景不能为空")
    @Schema(description = "安全验证业务场景", requiredMode = Schema.RequiredMode.REQUIRED)
    private CaptchaScene scene;

    @NotNull(message = "背景图渲染宽度不能为空")
    @Min(value = AuthConstants.CAPTCHA_BG_IMAGE_MIN_SIZE, message = "背景图渲染宽度过小")
    @Max(value = AuthConstants.CAPTCHA_BG_IMAGE_MAX_SIZE, message = "背景图渲染宽度过大")
    @Schema(description = "前端背景图渲染宽度（像素）", requiredMode = Schema.RequiredMode.REQUIRED, example = "340")
    private Integer bgImageWidth;

    @NotNull(message = "背景图渲染高度不能为空")
    @Min(value = AuthConstants.CAPTCHA_BG_IMAGE_MIN_SIZE, message = "背景图渲染高度过小")
    @Max(value = AuthConstants.CAPTCHA_BG_IMAGE_MAX_SIZE, message = "背景图渲染高度过大")
    @Schema(description = "前端背景图渲染高度（像素）", requiredMode = Schema.RequiredMode.REQUIRED, example = "204")
    private Integer bgImageHeight;

    @Min(value = AuthConstants.CAPTCHA_TEMPLATE_IMAGE_MIN_SIZE, message = "滑块图渲染宽度过小")
    @Max(value = AuthConstants.CAPTCHA_TEMPLATE_IMAGE_MAX_SIZE, message = "滑块图渲染宽度过大")
    @Schema(description = "前端滑块图渲染宽度（像素）", example = "62")
    private Integer templateImageWidth;

    @Min(value = AuthConstants.CAPTCHA_TEMPLATE_IMAGE_MIN_SIZE, message = "滑块图渲染高度过小")
    @Max(value = AuthConstants.CAPTCHA_TEMPLATE_IMAGE_MAX_SIZE, message = "滑块图渲染高度过大")
    @Schema(description = "前端滑块图渲染高度（像素）", example = "204")
    private Integer templateImageHeight;

    @NotNull(message = "滑动开始时间不能为空")
    @Schema(description = "滑动开始时间戳（毫秒）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long startTime;

    @NotNull(message = "滑动结束时间不能为空")
    @Schema(description = "滑动结束时间戳（毫秒）", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long stopTime;

    @NotEmpty(message = "行为轨迹不能为空")
    @Size(max = AuthConstants.CAPTCHA_TRACK_MAX_SIZE, message = "行为轨迹点数量超出限制")
    @Valid
    @Schema(description = "滑动行为轨迹点列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<CaptchaTrackPoint> trackList;
}
