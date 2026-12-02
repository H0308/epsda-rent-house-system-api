package org.epsda.auth.service.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.epsda.common.mybatisplus.entity.BaseAuditEntity;

/**
 * Created with IntelliJ IDEA.
 * Description: 角色与权限关联实体（对应 tb_auth_role_permission 表）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:02
 * Package Name: org.epsda.auth.service.entity
 * Project Name: epsda-java-base
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AuthRolePermission extends BaseAuditEntity {

    private Long roleId;

    private Long permissionId;
}
