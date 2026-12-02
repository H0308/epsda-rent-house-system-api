package org.epsda.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.epsda.auth.api.constants.AuthConstants;

/**
 * Created with IntelliJ IDEA.
 * Description: 更新管理员资料请求参数
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:58
 * Package Name: org.epsda.auth.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "更新管理员资料请求")
public class AdminUpdateRequest {

    @Size(max = AuthConstants.NICKNAME_MAX_LENGTH, message = "昵称长度超出限制")
    @Schema(description = "昵称")
    private String nickname;
}
