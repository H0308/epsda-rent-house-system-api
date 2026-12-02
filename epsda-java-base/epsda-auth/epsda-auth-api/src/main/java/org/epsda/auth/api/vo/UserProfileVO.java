package org.epsda.auth.api.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 当前登录普通用户资料视图
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:00
 * Package Name: org.epsda.auth.api.vo
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "当前普通用户资料")
public class UserProfileVO {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "用户 ID")
    private Long id;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像地址")
    private String avatar;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;

    @Schema(description = "角色编码列表")
    private List<String> roles = Collections.emptyList();

    @Schema(description = "权限标识列表")
    private List<String> permissions = Collections.emptyList();
}
