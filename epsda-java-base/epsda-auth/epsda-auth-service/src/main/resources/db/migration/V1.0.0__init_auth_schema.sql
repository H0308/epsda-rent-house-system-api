/*
 * Description: 初始化用户鉴权与 RBAC 核心表结构
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:20
 * Project Name: epsda-java-base
 */

CREATE TABLE IF NOT EXISTS `tb_auth_admin` (
    `id`              BIGINT UNSIGNED NOT NULL COMMENT '主键ID',
    `email`           VARCHAR(128)    NOT NULL COMMENT '管理员邮箱',
    `username`        VARCHAR(64)     NOT NULL COMMENT '管理员用户名',
    `password`        VARCHAR(128)    NOT NULL COMMENT '密码哈希（BCrypt）',
    `nickname`        VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '昵称',
    `avatar`          VARCHAR(512)    NOT NULL DEFAULT '' COMMENT '头像地址',
    `status`          TINYINT         NOT NULL DEFAULT 1 COMMENT '状态（0 禁用，1 正常）',
    `last_login_time` DATETIME        NULL     DEFAULT NULL COMMENT '最后登录时间',
    `create_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_user_id`  BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '创建人ID',
    `update_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_user_id`  BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '更新人ID',
    `deleted`         BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '虚拟删除标识（0 未删除，删除时置为主键ID）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_email_deleted` (`email`, `deleted`),
    UNIQUE KEY `uk_username_deleted` (`username`, `deleted`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='管理员账号表';

CREATE TABLE IF NOT EXISTS `tb_auth_user` (
    `id`              BIGINT UNSIGNED NOT NULL COMMENT '主键ID',
    `email`           VARCHAR(128)    NOT NULL COMMENT '用户邮箱',
    `password`        VARCHAR(128)    NOT NULL COMMENT '密码哈希（BCrypt）',
    `nickname`        VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '昵称',
    `avatar`          VARCHAR(512)    NOT NULL DEFAULT '' COMMENT '头像地址',
    `status`          TINYINT         NOT NULL DEFAULT 1 COMMENT '状态（0 禁用，1 正常）',
    `last_login_time` DATETIME        NULL     DEFAULT NULL COMMENT '最后登录时间',
    `create_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_user_id`  BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '创建人ID',
    `update_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_user_id`  BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '更新人ID',
    `deleted`         BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '虚拟删除标识（0 未删除，删除时置为主键ID）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_email_deleted` (`email`, `deleted`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='普通用户账号表';

CREATE TABLE IF NOT EXISTS `tb_auth_role` (
    `id`              BIGINT UNSIGNED NOT NULL COMMENT '主键ID',
    `account_type`    VARCHAR(16)     NOT NULL COMMENT '所属账号体系（admin 管理员，user 普通用户）',
    `role_code`       VARCHAR(64)     NOT NULL COMMENT '角色编码',
    `role_name`       VARCHAR(64)     NOT NULL COMMENT '角色名称',
    `status`          TINYINT         NOT NULL DEFAULT 1 COMMENT '状态（0 禁用，1 正常）',
    `sort`            INT             NOT NULL DEFAULT 0 COMMENT '排序号',
    `remark`          VARCHAR(255)    NOT NULL DEFAULT '' COMMENT '备注',
    `create_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_user_id`  BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '创建人ID',
    `update_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_user_id`  BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '更新人ID',
    `deleted`         BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '虚拟删除标识（0 未删除，删除时置为主键ID）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_type_role_code_deleted` (`account_type`, `role_code`, `deleted`),
    KEY `idx_account_type_status` (`account_type`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色表';

CREATE TABLE IF NOT EXISTS `tb_auth_permission` (
    `id`              BIGINT UNSIGNED NOT NULL COMMENT '主键ID',
    `account_type`    VARCHAR(16)     NOT NULL COMMENT '所属账号体系（admin 管理员，user 普通用户）',
    `parent_id`       BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '父级权限ID（根节点为 0）',
    `perm_type`       TINYINT         NOT NULL COMMENT '权限类型（1 目录，2 菜单，3 按钮或接口）',
    `perm_name`       VARCHAR(64)     NOT NULL COMMENT '权限或菜单名称',
    `perm_code`       VARCHAR(128)    NOT NULL COMMENT '权限标识编码',
    `route_path`      VARCHAR(255)    NOT NULL DEFAULT '' COMMENT '前端路由路径',
    `component`       VARCHAR(255)    NOT NULL DEFAULT '' COMMENT '前端组件路径',
    `icon`            VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '图标名称',
    `sort`            INT             NOT NULL DEFAULT 0 COMMENT '排序号',
    `status`          TINYINT         NOT NULL DEFAULT 1 COMMENT '状态（0 禁用，1 正常）',
    `create_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_user_id`  BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '创建人ID',
    `update_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_user_id`  BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '更新人ID',
    `deleted`         BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '虚拟删除标识（0 未删除，删除时置为主键ID）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_type_perm_code_deleted` (`account_type`, `perm_code`, `deleted`),
    KEY `idx_account_type_parent` (`account_type`, `parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='权限与菜单资源表';

CREATE TABLE IF NOT EXISTS `tb_auth_account_role` (
    `id`              BIGINT UNSIGNED NOT NULL COMMENT '主键ID',
    `account_type`    VARCHAR(16)     NOT NULL COMMENT '所属账号体系（admin 管理员，user 普通用户）',
    `account_id`      BIGINT UNSIGNED NOT NULL COMMENT '账号ID（对应 tb_auth_admin.id 或 tb_auth_user.id）',
    `role_id`         BIGINT UNSIGNED NOT NULL COMMENT '角色ID（对应 tb_auth_role.id）',
    `create_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_user_id`  BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '创建人ID',
    `update_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_user_id`  BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '更新人ID',
    `deleted`         BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '虚拟删除标识（0 未删除，删除时置为主键ID）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_type_account_role_deleted` (`account_type`, `account_id`, `role_id`, `deleted`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='账号角色关联表';

CREATE TABLE IF NOT EXISTS `tb_auth_role_permission` (
    `id`              BIGINT UNSIGNED NOT NULL COMMENT '主键ID',
    `role_id`         BIGINT UNSIGNED NOT NULL COMMENT '角色ID（对应 tb_auth_role.id）',
    `permission_id`   BIGINT UNSIGNED NOT NULL COMMENT '权限ID（对应 tb_auth_permission.id）',
    `create_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_user_id`  BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '创建人ID',
    `update_time`     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_user_id`  BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '更新人ID',
    `deleted`         BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '虚拟删除标识（0 未删除，删除时置为主键ID）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_role_perm_deleted` (`role_id`, `permission_id`, `deleted`),
    KEY `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色权限关联表';
