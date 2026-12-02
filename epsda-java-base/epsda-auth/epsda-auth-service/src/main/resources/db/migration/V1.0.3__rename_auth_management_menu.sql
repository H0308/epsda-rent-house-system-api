/*
 * Description: 将管理端一级目录更名为用户与权限管理
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 12:54
 * Project Name: epsda-java-base
 */

UPDATE `tb_auth_permission`
SET `perm_name` = '用户与权限管理'
WHERE `account_type` = 'admin'
    AND `perm_code` = 'auth:dir'
    AND `deleted` = 0
    AND `perm_name` = '权限管理';
