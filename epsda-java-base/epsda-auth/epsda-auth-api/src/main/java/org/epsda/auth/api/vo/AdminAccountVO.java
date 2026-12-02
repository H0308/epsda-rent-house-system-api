package org.epsda.auth.api.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 后台管理的管理员账号列表视图对象
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:00
 * Package Name: org.epsda.auth.api.vo
 * Project Name: epsda-java-base
 */
@Data
@Schema(description = "管理员账号信息")
public class AdminAccountVO {

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(description = "管理员 ID")
    private Long id;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像地址")
    private String avatar;

    @Schema(description = "状态（0 禁用，1 正常）")
    private Integer status;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "已分配的角色 ID 列表")
    private List<String> roleIds = Collections.emptyList();
}
