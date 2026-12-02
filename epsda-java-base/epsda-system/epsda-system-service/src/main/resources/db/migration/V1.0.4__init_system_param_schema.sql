/*
 * Description: 初始化系统参数表结构
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 10:00
 * Project Name: epsda-java-base
 */

CREATE TABLE IF NOT EXISTS `tb_sys_param` (
    `id`             BIGINT UNSIGNED NOT NULL COMMENT '主键ID',
    `param_key`      VARCHAR(64)     NOT NULL COMMENT '参数键（创建后只读不可改）',
    `param_name`     VARCHAR(64)     NOT NULL COMMENT '参数名称',
    `param_value`    VARCHAR(1024)   NOT NULL DEFAULT '' COMMENT '参数值',
    `value_type`     VARCHAR(16)     NOT NULL DEFAULT 'STRING' COMMENT '参数值类型（STRING/NUMBER/BOOLEAN/JSON，创建后只读不可改）',
    `builtin`        TINYINT         NOT NULL DEFAULT 0 COMMENT '是否系统内置（0 否，1 是；内置参数禁止删除）',
    `remark`         VARCHAR(255)    NOT NULL DEFAULT '' COMMENT '备注',
    `create_time`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_user_id` BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '创建人ID',
    `update_time`    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_user_id` BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '更新人ID',
    `deleted`        BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '虚拟删除标识（0 未删除，删除时置为主键ID）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_param_key_deleted` (`param_key`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统参数表';
