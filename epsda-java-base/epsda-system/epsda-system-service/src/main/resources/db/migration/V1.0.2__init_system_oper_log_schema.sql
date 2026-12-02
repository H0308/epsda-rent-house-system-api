/*
 * Description: 初始化系统操作日志表结构（严格保留审计字段与虚拟删除列）
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:15
 * Project Name: epsda-java-base
 */

CREATE TABLE IF NOT EXISTS `tb_oper_log` (
    `id`               BIGINT UNSIGNED NOT NULL COMMENT '主键ID',
    `event_id`         VARCHAR(64)     NOT NULL COMMENT '全局事件唯一标识（用于 MQ 消费幂等去重）',
    `trace_id`         VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '链路追踪标识',
    `service_name`     VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '来源微服务名称',
    `module`           VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '业务模块名称',
    `title`            VARCHAR(128)    NOT NULL DEFAULT '' COMMENT '操作描述',
    `oper_type`        VARCHAR(32)     NOT NULL DEFAULT 'OTHER' COMMENT '操作类型编码（CREATE/UPDATE/DELETE/LOGIN/LOGOUT等）',
    `operator_type`    VARCHAR(16)     NOT NULL DEFAULT 'anonymous' COMMENT '操作人账号体系（admin/user/anonymous）',
    `operator_id`      BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '操作人账号ID',
    `operator_account` VARCHAR(128)    NOT NULL DEFAULT '' COMMENT '操作人账号快照（登录邮箱）',
    `operator_name`    VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '操作人展示名称快照（昵称）',
    `request_method`   VARCHAR(16)     NOT NULL DEFAULT '' COMMENT 'HTTP请求方法',
    `request_uri`      VARCHAR(255)    NOT NULL DEFAULT '' COMMENT 'HTTP请求路径',
    `method_name`      VARCHAR(255)    NOT NULL DEFAULT '' COMMENT '后端控制器方法签名',
    `client_ip`        VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '客户端IP地址',
    `user_agent`       VARCHAR(512)    NOT NULL DEFAULT '' COMMENT '客户端User-Agent',
    `request_params`   TEXT            NULL COMMENT '脱敏截断后的请求入参JSON',
    `response_result`  TEXT            NULL COMMENT '脱敏截断后的响应摘要JSON',
    `status`           TINYINT         NOT NULL DEFAULT 1 COMMENT '操作结果状态（0 失败，1 成功）',
    `error_code`       VARCHAR(32)     NOT NULL DEFAULT '' COMMENT '失败错误码',
    `error_message`    VARCHAR(1024)   NOT NULL DEFAULT '' COMMENT '失败异常原因摘要',
    `cost_ms`          BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '接口执行耗时（毫秒）',
    `operate_time`     DATETIME        NOT NULL COMMENT '实际操作发生时间',
    `create_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_user_id`   BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '创建人ID',
    `update_time`      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_user_id`   BIGINT UNSIGNED NULL     DEFAULT NULL COMMENT '更新人ID',
    `deleted`          BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '虚拟删除标识（0 未删除，删除时置为主键ID）',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_event_id_deleted` (`event_id`, `deleted`),
    KEY `idx_operate_time` (`operate_time`),
    KEY `idx_operator_time` (`operator_id`, `operate_time`),
    KEY `idx_module_status_time` (`module`, `status`, `operate_time`),
    KEY `idx_trace_id` (`trace_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统操作日志表';
