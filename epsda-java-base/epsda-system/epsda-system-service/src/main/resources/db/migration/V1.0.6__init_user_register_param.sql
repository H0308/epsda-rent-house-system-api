/*
 * Description: 初始化普通用户注册开关内置参数（默认开放注册）
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 16:30
 * Project Name: epsda-java-base
 */

INSERT INTO `tb_sys_param` (`id`, `param_key`, `param_name`, `param_value`, `value_type`, `builtin`, `remark`)
VALUES (3, 'sys.user_register_enabled', '用户注册开关', 'true', 'BOOLEAN', 1, '为 false 时关闭普通用户注册与注册验证码发送');
