package org.epsda.auth.service.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.epsda.common.mybatisplus.entity.BaseAuditEntity;

/**
 * Created with IntelliJ IDEA.
 * Description: 账号与角色关联实体（对应 tb_auth_account_role 表）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:02
 * Package Name: org.epsda.auth.service.entity
 * Project Name: epsda-java-base
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AuthAccountRole extends BaseAuditEntity {

    private String accountType;

    private Long accountId;

    private Long roleId;
}
