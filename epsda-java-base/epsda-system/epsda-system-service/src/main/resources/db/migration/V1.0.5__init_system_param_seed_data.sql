/*
 * Description: 初始化系统内置参数（系统名称、默认头像地址）
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 14:00
 * Project Name: epsda-java-base
 */

INSERT INTO `tb_sys_param` (`id`, `param_key`, `param_name`, `param_value`, `value_type`, `builtin`, `remark`)
VALUES (1, 'sys.site_name', '系统名称', 'EPSDA后台管理', 'STRING', 1, '用于邮件主题前缀等需要展示系统名称的场景'),
       (2, 'sys.default_avatar_url', '默认头像地址', 'https://epsda-java-base-bucket.oss-cn-hangzhou.aliyuncs.com/default_avatar.png', 'STRING', 1, '新建账号与重置头像时使用的默认头像');
