/*
 * Description: 移除管理员与普通用户头像列的默认头像地址，恢复为空串默认值（默认头像改由系统参数 sys.default_avatar_url 提供，已有数据保持不变）
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 16:00
 * Project Name: epsda-java-base
 */

ALTER TABLE `tb_auth_admin`
    MODIFY COLUMN `avatar` VARCHAR(512) NOT NULL DEFAULT '' COMMENT '头像地址';

ALTER TABLE `tb_auth_user`
    MODIFY COLUMN `avatar` VARCHAR(512) NOT NULL DEFAULT '' COMMENT '头像地址';
