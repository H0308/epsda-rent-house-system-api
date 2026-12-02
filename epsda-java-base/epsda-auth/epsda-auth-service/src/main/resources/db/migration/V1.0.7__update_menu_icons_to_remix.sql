/*
 * Description: 将管理端目录与菜单图标统一调整为 Remix Icon 图标集（ri:）完整名称
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 11:30
 * Project Name: epsda-java-base
 */

UPDATE `tb_auth_permission`
SET `icon` = CASE `perm_code`
                 WHEN 'auth:dir' THEN 'ri:shield-line'
                 WHEN 'auth:admin:menu' THEN 'ri:admin-line'
                 WHEN 'auth:user:menu' THEN 'ri:group-line'
                 WHEN 'auth:role:menu' THEN 'ri:verified-badge-line'
                 WHEN 'auth:perm:menu' THEN 'ri:key-2-line'
                 WHEN 'system:dir' THEN 'ri:settings-3-line'
                 WHEN 'system:operlog:menu' THEN 'ri:file-list-3-line'
             END
WHERE `account_type` = 'admin'
  AND `deleted` = 0
  AND `perm_code` IN ('auth:dir', 'auth:admin:menu', 'auth:user:menu', 'auth:role:menu',
                      'auth:perm:menu', 'system:dir', 'system:operlog:menu');
