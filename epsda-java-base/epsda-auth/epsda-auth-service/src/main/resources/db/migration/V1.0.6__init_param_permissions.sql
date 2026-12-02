/*
 * Description: 初始化系统参数菜单与按钮权限并授权给超级管理员角色
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 10:00
 * Project Name: epsda-java-base
 */

SET @system_dir_id = (
    SELECT `id`
    FROM `tb_auth_permission`
    WHERE `account_type` = 'admin'
      AND `perm_code` = 'system:dir'
      AND `deleted` = 0
    LIMIT 1
);

-- 新增「参数设置」菜单与查询、新增、编辑、删除按钮权限
INSERT INTO `tb_auth_permission` (`id`, `account_type`, `parent_id`, `perm_type`, `perm_name`, `perm_code`, `route_path`, `component`, `icon`, `sort`, `status`)
VALUES (202, 'admin', @system_dir_id, 2, '参数设置', 'system:param:menu', '/system/params', 'system/param/index', 'ri:equalizer-line', 5, 1),
       (2021, 'admin', 202, 3, '查询系统参数', 'system:param:list', '', '', '', 1, 1),
       (2022, 'admin', 202, 3, '新增系统参数', 'system:param:create', '', '', '', 2, 1),
       (2023, 'admin', 202, 3, '编辑系统参数', 'system:param:update', '', '', '', 3, 1),
       (2024, 'admin', 202, 3, '删除系统参数', 'system:param:delete', '', '', '', 4, 1);

-- 为超级管理员角色（role_id = 1）绑定系统参数菜单与按钮权限
INSERT INTO `tb_auth_role_permission` (`id`, `role_id`, `permission_id`)
VALUES (10033, 1, 202),
       (10034, 1, 2021),
       (10035, 1, 2022),
       (10036, 1, 2023),
       (10037, 1, 2024);
