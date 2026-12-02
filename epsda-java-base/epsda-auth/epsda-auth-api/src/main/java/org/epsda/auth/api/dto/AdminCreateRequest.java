package org.epsda.auth.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.epsda.auth.api.constants.AuthConstants;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 创建管理员账号请求参数
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:58
 * Package Name: org.epsda.auth.api.dto
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "创建管理员账号请求")
public class AdminCreateRequest {

    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Size(max = AuthConstants.EMAIL_MAX_LENGTH, message = "邮箱长度超出限制")
    @Schema(description = "管理员邮箱", requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @NotBlank(message = "用户名不能为空")
    @Size(max = AuthConstants.USERNAME_MAX_LENGTH, message = "用户名长度超出限制")
    @Schema(description = "管理员用户名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = AuthConstants.PASSWORD_MIN_LENGTH, max = AuthConstants.PASSWORD_MAX_LENGTH, message = "密码长度需在 8 到 64 位之间")
    @Schema(description = "初始密码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @Size(max = AuthConstants.NICKNAME_MAX_LENGTH, message = "昵称长度超出限制")
    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "初始分配的管理员角色 ID 列表")
    private List<Long> roleIds;
}
