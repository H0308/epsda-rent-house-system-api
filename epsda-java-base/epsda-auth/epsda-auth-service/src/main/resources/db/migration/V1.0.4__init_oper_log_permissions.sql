/*
 * Description: 初始化系统管理目录（如不存在）及操作日志菜单与按钮权限并授权给超级管理员
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:25
 * Project Name: epsda-java-base
 */

-- 若尚未初始化「系统管理」一级目录，则自动创建
INSERT INTO `tb_auth_permission` (`id`, `account_type`, `parent_id`, `perm_type`, `perm_name`, `perm_code`, `route_path`, `component`, `icon`, `sort`, `status`)
SELECT 200, 'admin', 0, 1, '系统管理', 'system:dir', '/system', 'Layout', 'settings', 2, 1
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1
    FROM `tb_auth_permission`
    WHERE `account_type` = 'admin'
      AND `perm_code` = 'system:dir'
      AND `deleted` = 0
);

SET @system_dir_id = (
    SELECT `id`
    FROM `tb_auth_permission`
    WHERE `account_type` = 'admin'
      AND `perm_code` = 'system:dir'
      AND `deleted` = 0
    LIMIT 1
);

-- 新增「操作日志」菜单与查询、删除、清理按钮权限
INSERT INTO `tb_auth_permission` (`id`, `account_type`, `parent_id`, `perm_type`, `perm_name`, `perm_code`, `route_path`, `component`, `icon`, `sort`, `status`)
VALUES (201, 'admin', @system_dir_id, 2, '操作日志', 'system:operlog:menu', '/system/oper-logs', 'system/oper-log/index', 'file-text', 10, 1),
       (2011, 'admin', 201, 3, '查询操作日志', 'system:operlog:list', '', '', '', 1, 1),
       (2012, 'admin', 201, 3, '删除操作日志', 'system:operlog:delete', '', '', '', 2, 1),
       (2013, 'admin', 201, 3, '清理操作日志', 'system:operlog:clean', '', '', '', 3, 1);

-- 为超级管理员角色（role_id = 1）补充系统管理目录及操作日志权限绑定
INSERT INTO `tb_auth_role_permission` (`id`, `role_id`, `permission_id`)
SELECT 10026, 1, @system_dir_id
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1
    FROM `tb_auth_role_permission`
    WHERE `role_id` = 1
      AND `permission_id` = @system_dir_id
      AND `deleted` = 0
);

INSERT INTO `tb_auth_role_permission` (`id`, `role_id`, `permission_id`)
VALUES (10027, 1, 201),
       (10028, 1, 2011),
       (10029, 1, 2012),
       (10030, 1, 2013);
