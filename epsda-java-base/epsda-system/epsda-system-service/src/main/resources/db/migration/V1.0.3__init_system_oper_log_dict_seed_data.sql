/*
 * Description: 初始化操作日志内置数据字典（操作类型与操作结果状态）
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:16
 * Project Name: epsda-java-base
 */

INSERT INTO `tb_dict_type` (`id`, `dict_code`, `dict_name`, `status`, `builtin`, `sort`, `remark`)
VALUES (2, 'system_oper_type', '操作日志类型', 1, 1, 1, '系统内置操作日志业务操作类型字典'),
       (3, 'system_oper_status', '操作日志结果状态', 1, 1, 2, '系统内置操作日志执行结果字典（0 失败，1 成功）');

INSERT INTO `tb_dict_data` (`id`, `dict_type_id`, `item_label`, `item_value`, `tag_type`, `default_flag`, `sort`, `status`, `remark`)
VALUES (201, 2, '新增', 'CREATE', 'success', 0, 1, 1, '新增数据操作'),
       (202, 2, '修改', 'UPDATE', 'primary', 0, 2, 1, '修改数据操作'),
       (203, 2, '删除', 'DELETE', 'danger', 0, 3, 1, '删除数据操作'),
       (204, 2, '启停', 'STATUS', 'warning', 0, 4, 1, '启用或禁用状态变更'),
       (205, 2, '授权', 'GRANT', 'warning', 0, 5, 1, '角色或权限分配'),
       (206, 2, '登录', 'LOGIN', 'success', 0, 6, 1, '账号登录'),
       (207, 2, '登出', 'LOGOUT', 'info', 0, 7, 1, '账号登出'),
       (208, 2, '注册', 'REGISTER', 'success', 0, 8, 1, '账号注册'),
       (209, 2, '上传', 'UPLOAD', 'primary', 0, 9, 1, '文件上传'),
       (210, 2, '缓存维护', 'CACHE', 'warning', 0, 10, 1, '缓存刷新或清理'),
       (211, 2, '清理', 'CLEAN', 'danger', 0, 11, 1, '批量或历史数据清理'),
       (212, 2, '导出', 'EXPORT', 'info', 0, 12, 1, '数据导出'),
       (213, 2, '导入', 'IMPORT', 'info', 0, 13, 1, '数据导入'),
       (214, 2, '其他', 'OTHER', 'info', 1, 14, 1, '其他业务操作'),
       (301, 3, '成功', '1', 'success', 1, 1, 1, '操作执行成功'),
       (302, 3, '失败', '0', 'danger', 0, 2, 1, '操作执行失败');
