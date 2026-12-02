package org.epsda.auth.api.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 登录成功响应视图对象
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:00
 * Package Name: org.epsda.auth.api.vo
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "登录响应")
public class LoginResponse {

    @Schema(description = "令牌请求头名称", example = "Authorization")
    private String tokenName;

    @Schema(description = "令牌前缀", example = "Bearer")
    private String tokenPrefix;

    @Schema(description = "JWT 令牌内容")
    private String tokenValue;

    @Schema(description = "令牌剩余有效期（秒）")
    private Long tokenTimeout;

    @Schema(description = "账号体系类型（admin / user）")
    private String accountType;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "账号 ID")
    private Long accountId;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像地址")
    private String avatar;

    @Schema(description = "角色编码列表")
    private List<String> roles = Collections.emptyList();

    @Schema(description = "权限标识列表")
    private List<String> permissions = Collections.emptyList();
}
