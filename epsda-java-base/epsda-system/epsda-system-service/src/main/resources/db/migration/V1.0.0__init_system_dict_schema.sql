/*
 * Description: 初始化系统基础元数据服务字典类型与字典项核心表结构
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:38
 * Project Name: epsda-java-base
 */

CREATE TABLE IF NOT EXISTS `tb_dict_type` (
    `id`             BIGINT UNSIGNED NOT NULL COMMENT '主键ID',
    `dict_code`      VARCHAR(64)     NOT NULL COMMENT '字典唯一编码（创建后只读不可改）',
    `dict_name`      VARCHAR(64)     NOT NULL COMMENT '字典类型名称',
    `status`         TINYINT         NOT NULL DEFAULT 1 COMMENT '状态（0 禁用，1 正常）',
    `builtin`        TINYINT         NOT NULL DEFAULT 0 COMMENT '是否系统内置（0 否，1 是；内置字典禁止禁用或删除）',
    `sort`           INT             NOT NULL DEFAULT 0 COMMENT '排序号',
    `remark`         VARCHAR(255)    NOT NULL DEFAULT '' COMMENT '备注',
    `create_time`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_user_id` BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '创建人ID',
    `update_time`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_user_id` BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '更新人ID',
    `deleted`        BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '虚拟删除标识（0 未删除，删除时置为主键ID）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_dict_code_deleted` (`dict_code`, `deleted`),
    KEY `idx_status_sort` (`status`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统字典类型表';

CREATE TABLE IF NOT EXISTS `tb_dict_data` (
    `id`             BIGINT UNSIGNED NOT NULL COMMENT '主键ID',
    `dict_type_id`   BIGINT UNSIGNED NOT NULL COMMENT '所属字典类型ID（对应 tb_dict_type.id）',
    `item_label`     VARCHAR(64)     NOT NULL COMMENT '展示标签文案',
    `item_value`     VARCHAR(64)     NOT NULL COMMENT '业务存储值（同字典类型下唯一）',
    `tag_type`       VARCHAR(16)     NOT NULL DEFAULT '' COMMENT '前端标签语义（primary/success/info/warning/danger，空串为默认）',
    `default_flag`   TINYINT         NOT NULL DEFAULT 0 COMMENT '是否默认选项（0 否，1 是）',
    `sort`           INT             NOT NULL DEFAULT 0 COMMENT '排序号',
    `status`         TINYINT         NOT NULL DEFAULT 1 COMMENT '状态（0 禁用，1 正常）',
    `remark`         VARCHAR(255)    NOT NULL DEFAULT '' COMMENT '备注',
    `create_time`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_user_id` BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '创建人ID',
    `update_time`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_user_id` BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '更新人ID',
    `deleted`        BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '虚拟删除标识（0 未删除，删除时置为主键ID）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_type_value_deleted` (`dict_type_id`, `item_value`, `deleted`),
    KEY `idx_type_status_sort` (`dict_type_id`, `status`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统字典数据项表';
