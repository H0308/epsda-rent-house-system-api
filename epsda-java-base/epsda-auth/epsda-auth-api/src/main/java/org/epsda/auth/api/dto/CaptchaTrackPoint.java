package org.epsda.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Created with IntelliJ IDEA.
 * Description: 滑动拼图交互行为轨迹点
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 11:32
 * Package Name: org.epsda.auth.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "滑动拼图行为轨迹点")
public class CaptchaTrackPoint {

    @NotNull(message = "轨迹横坐标不能为空")
    @Schema(description = "相对起点的水平位移（像素）", requiredMode = Schema.RequiredMode.REQUIRED, example = "12.5")
    private Float x;

    @NotNull(message = "轨迹纵坐标不能为空")
    @Schema(description = "相对起点的垂直偏移（像素）", requiredMode = Schema.RequiredMode.REQUIRED, example = "1.0")
    private Float y;

    @NotNull(message = "轨迹时间偏移不能为空")
    @Schema(description = "相对滑动起始时间的耗时（毫秒）", requiredMode = Schema.RequiredMode.REQUIRED, example = "45.0")
    private Float t;

    @NotBlank(message = "轨迹动作类型不能为空")
    @Schema(description = "动作类型（DOWN / MOVE / UP）", requiredMode = Schema.RequiredMode.REQUIRED, example = "MOVE")
    private String type;
}
