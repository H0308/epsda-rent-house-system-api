package org.epsda.auth.service.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.epsda.common.mybatisplus.entity.BaseAuditEntity;

/**
 * Created with IntelliJ IDEA.
 * Description: 权限与菜单资源实体（对应 tb_auth_permission 表）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:02
 * Package Name: org.epsda.auth.service.entity
 * Project Name: epsda-java-base
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AuthPermission extends BaseAuditEntity {

    private String accountType;

    private Long parentId;

    private Integer permType;

    private String permName;

    private String permCode;

    private String routePath;

    private String component;

    private String icon;

    private Integer sort;

    private Integer status;
}
