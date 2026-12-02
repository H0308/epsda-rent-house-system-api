/*
 * Description: 为管理员与普通用户头像字段设置默认头像地址、回填历史空头像并补充用户资料编辑权限
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 11:20
 * Project Name: epsda-java-base
 */

ALTER TABLE `tb_auth_admin`
    MODIFY COLUMN `avatar` VARCHAR(512) NOT NULL
        DEFAULT 'https://epsda-java-base-bucket.oss-cn-hangzhou.aliyuncs.com/default_avatar.png'
        COMMENT '头像地址';

ALTER TABLE `tb_auth_user`
    MODIFY COLUMN `avatar` VARCHAR(512) NOT NULL
        DEFAULT 'https://epsda-java-base-bucket.oss-cn-hangzhou.aliyuncs.com/default_avatar.png'
        COMMENT '头像地址';

UPDATE `tb_auth_admin`
SET `avatar` = 'https://epsda-java-base-bucket.oss-cn-hangzhou.aliyuncs.com/default_avatar.png'
WHERE `avatar` = '';

UPDATE `tb_auth_user`
SET `avatar` = 'https://epsda-java-base-bucket.oss-cn-hangzhou.aliyuncs.com/default_avatar.png'
WHERE `avatar` = '';

-- 补充后台编辑普通用户（如重置违规头像）权限并授权给超级管理员角色
INSERT INTO `tb_auth_permission` (`id`, `account_type`, `parent_id`, `perm_type`, `perm_name`, `perm_code`, `route_path`, `component`, `icon`, `sort`, `status`)
VALUES (1025, 'admin', 102, 3, '编辑普通用户', 'auth:user:update', '', '', '', 5, 1);

INSERT INTO `tb_auth_role_permission` (`id`, `role_id`, `permission_id`)
VALUES (10025, 1, 1025);
