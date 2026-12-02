package org.epsda.auth.service.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.epsda.common.mybatisplus.entity.BaseAuditEntity;

import java.time.LocalDateTime;

/**
 * Created with IntelliJ IDEA.
 * Description: 普通用户账号实体（对应 tb_auth_user 表）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:02
 * Package Name: org.epsda.auth.service.entity
 * Project Name: epsda-java-base
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AuthUser extends BaseAuditEntity {

    private String email;

    private String password;

    private String nickname;

    private String avatar;

    private Integer status;

    private LocalDateTime lastLoginTime;
}
