package org.epsda.system.api.constants;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统基础元数据模块管理端权限标识常量
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:18
 * Package Name: org.epsda.system.api.constants
 * Project Name: epsda-java-base
 */
public final class SystemPermissionCodes {

    /** 查询字典类型 */
    public static final String DICT_TYPE_LIST = "system:dict:type:list";
    /** 新增字典类型 */
    public static final String DICT_TYPE_CREATE = "system:dict:type:create";
    /** 编辑字典类型 */
    public static final String DICT_TYPE_UPDATE = "system:dict:type:update";
    /** 启停字典类型 */
    public static final String DICT_TYPE_STATUS = "system:dict:type:status";
    /** 删除字典类型 */
    public static final String DICT_TYPE_DELETE = "system:dict:type:delete";

    /** 查询字典项 */
    public static final String DICT_ITEM_LIST = "system:dict:item:list";
    /** 新增字典项 */
    public static final String DICT_ITEM_CREATE = "system:dict:item:create";
    /** 编辑字典项 */
    public static final String DICT_ITEM_UPDATE = "system:dict:item:update";
    /** 启停字典项 */
    public static final String DICT_ITEM_STATUS = "system:dict:item:status";
    /** 删除字典项 */
    public static final String DICT_ITEM_DELETE = "system:dict:item:delete";

    /** 手动刷新字典缓存 */
    public static final String DICT_CACHE_REFRESH = "system:dict:cache:refresh";

    /** 查询操作日志列表与详情 */
    public static final String OPER_LOG_LIST = "system:operlog:list";
    /** 虚拟删除操作日志 */
    public static final String OPER_LOG_DELETE = "system:operlog:delete";
    /** 按保留天数清理操作日志 */
    public static final String OPER_LOG_CLEAN = "system:operlog:clean";

    /** 查询系统参数 */
    public static final String PARAM_LIST = "system:param:list";
    /** 新增系统参数 */
    public static final String PARAM_CREATE = "system:param:create";
    /** 编辑系统参数 */
    public static final String PARAM_UPDATE = "system:param:update";
    /** 删除系统参数 */
    public static final String PARAM_DELETE = "system:param:delete";

    private SystemPermissionCodes() {
    }
}
