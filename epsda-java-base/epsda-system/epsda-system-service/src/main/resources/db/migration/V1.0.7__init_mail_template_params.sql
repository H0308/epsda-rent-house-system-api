/*
 * Description: 初始化验证码邮件与密码重置邮件正文模板内置参数
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 17:00
 * Project Name: epsda-java-base
 */

INSERT INTO `tb_sys_param` (`id`, `param_key`, `param_name`, `param_value`, `value_type`, `builtin`, `remark`)
VALUES (4, 'mail.verify_code_template', '验证码邮件模板',
        '您好，您的{scene}为：{code}，有效期 {minutes} 分钟，请勿泄露给他人。',
        'STRING', 1, '可用占位符：{siteName} 系统名称、{scene} 验证码场景、{code} 验证码、{minutes} 有效分钟数；必须包含 {code}，否则使用内置默认模板'),
       (5, 'mail.password_reset_by_admin_template', '管理员重置密码邮件模板',
        '您好，管理员已为您重置登录密码，您的新随机密码为：{password}。为保障账号安全，请使用该密码登录后尽快前往个人中心修改密码，切勿泄露给他人。',
        'STRING', 1, '可用占位符：{siteName} 系统名称、{password} 新随机密码；必须包含 {password}，否则使用内置默认模板'),
       (6, 'mail.password_reset_by_self_template', '本人重置密码邮件模板',
        '您好，您的账号密码已重置成功，您的新随机密码为：{password}。为保障账号安全，请使用该密码登录后尽快前往个人中心修改密码，切勿泄露给他人。',
        'STRING', 1, '可用占位符：{siteName} 系统名称、{password} 新随机密码；必须包含 {password}，否则使用内置默认模板');
