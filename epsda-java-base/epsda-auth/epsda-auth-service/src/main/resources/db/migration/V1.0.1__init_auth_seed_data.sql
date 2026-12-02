/*
 * Description: 初始化内置角色与基础权限菜单数据
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:20
 * Project Name: epsda-java-base
 */

-- 内置角色：管理员超管角色、普通用户默认角色
INSERT INTO `tb_auth_role` (`id`, `account_type`, `role_code`, `role_name`, `status`, `sort`, `remark`)
VALUES (1, 'admin', 'SUPER_ADMIN', '超级管理员', 1, 0, '系统内置超级管理员角色，拥有管理端全部权限'),
       (2, 'user', 'USER', '普通用户', 1, 0, '系统内置普通用户默认角色');

-- 管理端权限与菜单树：目录 -> 菜单 -> 按钮/接口
INSERT INTO `tb_auth_permission` (`id`, `account_type`, `parent_id`, `perm_type`, `perm_name`, `perm_code`, `route_path`, `component`, `icon`, `sort`, `status`)
VALUES (100, 'admin', 0, 1, '权限管理', 'auth:dir', '/system/auth', 'Layout', 'shield', 1, 1),

       (101, 'admin', 100, 2, '管理员管理', 'auth:admin:menu', '/system/auth/admins', 'system/auth/admin/index', 'user-cog', 1, 1),
       (1011, 'admin', 101, 3, '查询管理员', 'auth:admin:list', '', '', '', 1, 1),
       (1012, 'admin', 101, 3, '新增管理员', 'auth:admin:create', '', '', '', 2, 1),
       (1013, 'admin', 101, 3, '编辑管理员', 'auth:admin:update', '', '', '', 3, 1),
       (1014, 'admin', 101, 3, '删除管理员', 'auth:admin:delete', '', '', '', 4, 1),
       (1015, 'admin', 101, 3, '启停管理员', 'auth:admin:status', '', '', '', 5, 1),
       (1016, 'admin', 101, 3, '分配管理员角色', 'auth:admin:role', '', '', '', 6, 1),

       (102, 'admin', 100, 2, '普通用户管理', 'auth:user:menu', '/system/auth/users', 'system/auth/user/index', 'users', 2, 1),
       (1021, 'admin', 102, 3, '查询普通用户', 'auth:user:list', '', '', '', 1, 1),
       (1022, 'admin', 102, 3, '启停普通用户', 'auth:user:status', '', '', '', 2, 1),
       (1023, 'admin', 102, 3, '删除普通用户', 'auth:user:delete', '', '', '', 3, 1),
       (1024, 'admin', 102, 3, '分配用户角色', 'auth:user:role', '', '', '', 4, 1),

       (103, 'admin', 100, 2, '角色管理', 'auth:role:menu', '/system/auth/roles', 'system/auth/role/index', 'badge-check', 3, 1),
       (1031, 'admin', 103, 3, '查询角色', 'auth:role:list', '', '', '', 1, 1),
       (1032, 'admin', 103, 3, '新增角色', 'auth:role:create', '', '', '', 2, 1),
       (1033, 'admin', 103, 3, '编辑角色', 'auth:role:update', '', '', '', 3, 1),
       (1034, 'admin', 103, 3, '删除角色', 'auth:role:delete', '', '', '', 4, 1),
       (1035, 'admin', 103, 3, '分配角色权限', 'auth:role:perm', '', '', '', 5, 1),

       (104, 'admin', 100, 2, '权限菜单管理', 'auth:perm:menu', '/system/auth/permissions', 'system/auth/permission/index', 'key', 4, 1),
       (1041, 'admin', 104, 3, '查询权限树', 'auth:perm:list', '', '', '', 1, 1),
       (1042, 'admin', 104, 3, '新增权限', 'auth:perm:create', '', '', '', 2, 1),
       (1043, 'admin', 104, 3, '编辑权限', 'auth:perm:update', '', '', '', 3, 1),
       (1044, 'admin', 104, 3, '删除权限', 'auth:perm:delete', '', '', '', 4, 1);

-- 为超级管理员角色绑定全部初始权限节点
INSERT INTO `tb_auth_role_permission` (`id`, `role_id`, `permission_id`)
VALUES (10001, 1, 100),
       (10002, 1, 101),
       (10003, 1, 1011),
       (10004, 1, 1012),
       (10005, 1, 1013),
       (10006, 1, 1014),
       (10007, 1, 1015),
       (10008, 1, 1016),
       (10009, 1, 102),
       (10010, 1, 1021),
       (10011, 1, 1022),
       (10012, 1, 1023),
       (10013, 1, 1024),
       (10014, 1, 103),
       (10015, 1, 1031),
       (10016, 1, 1032),
       (10017, 1, 1033),
       (10018, 1, 1034),
       (10019, 1, 1035),
       (10020, 1, 104),
       (10021, 1, 1041),
       (10022, 1, 1042),
       (10023, 1, 1043),
       (10024, 1, 1044);
