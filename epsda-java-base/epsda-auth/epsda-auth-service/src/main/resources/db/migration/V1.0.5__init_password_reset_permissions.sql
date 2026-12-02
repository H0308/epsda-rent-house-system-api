/*
 * Description: 补充管理员与普通用户重置密码独立权限节点并授权给超级管理员角色
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 21:15
 * Project Name: epsda-java-base
 */

INSERT INTO `tb_auth_permission` (`id`, `account_type`, `parent_id`, `perm_type`, `perm_name`, `perm_code`, `route_path`, `component`, `icon`, `sort`, `status`)
VALUES (1017, 'admin', 101, 3, '重置管理员密码', 'auth:admin:reset-password', '', '', '', 7, 1),
       (1026, 'admin', 102, 3, '重置普通用户密码', 'auth:user:reset-password', '', '', '', 6, 1);

INSERT INTO `tb_auth_role_permission` (`id`, `role_id`, `permission_id`)
VALUES (10031, 1, 1017),
       (10032, 1, 1026);
