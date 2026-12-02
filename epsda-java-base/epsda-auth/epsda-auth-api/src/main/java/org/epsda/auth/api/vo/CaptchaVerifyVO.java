package org.epsda.auth.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created with IntelliJ IDEA.
 * Description: 人机安全验证核验成功响应结果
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
@Schema(description = "人机安全验证通过响应")
public class CaptchaVerifyVO {

    @Schema(description = "一次性安全验证通过票据")
    private String captchaToken;

    @Schema(description = "票据有效期（秒）")
    private Long expireSeconds;
}
