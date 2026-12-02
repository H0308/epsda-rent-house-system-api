/*
 * Description: 初始化系统基础内置字典种子数据
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:38
 * Project Name: epsda-java-base
 */

INSERT INTO `tb_dict_type` (`id`, `dict_code`, `dict_name`, `status`, `builtin`, `sort`, `remark`)
VALUES (1, 'common_enable_status', '通用启停状态', 1, 1, 0, '系统内置通用启停状态字典（0 禁用，1 正常）');

INSERT INTO `tb_dict_data` (`id`, `dict_type_id`, `item_label`, `item_value`, `tag_type`, `default_flag`, `sort`, `status`, `remark`)
VALUES (101, 1, '正常', '1', 'success', 1, 1, 1, '启用状态'),
       (102, 1, '禁用', '0', 'danger', 0, 2, 1, '禁用状态');
