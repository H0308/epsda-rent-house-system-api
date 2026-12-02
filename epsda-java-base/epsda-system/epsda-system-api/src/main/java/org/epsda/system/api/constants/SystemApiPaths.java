package org.epsda.system.api.constants;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统基础元数据模块统一接口路径常量
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:18
 * Package Name: org.epsda.system.api.constants
 * Project Name: epsda-java-base
 */
public final class SystemApiPaths {

    /**
     * 管理端字典类型维护接口路径
     */
    public static final String ADMIN_DICT_TYPES_BASE = "/api/admin/system/dict/types";

    /**
     * 管理端字典项维护接口路径
     */
    public static final String ADMIN_DICT_ITEMS_BASE = "/api/admin/system/dict/items";

    /**
     * 管理端字典只读消费接口路径
     */
    public static final String ADMIN_DICT_DATA_BASE = "/api/admin/system/dict/data";

    /**
     * 管理端字典缓存运维接口路径
     */
    public static final String ADMIN_DICT_CACHE_BASE = "/api/admin/system/dict/cache";

    /**
     * 管理端操作日志管理接口路径
     */
    public static final String ADMIN_OPER_LOGS_BASE = "/api/admin/system/oper-logs";

    /**
     * 管理端系统参数维护接口路径
     */
    public static final String ADMIN_PARAMS_BASE = "/api/admin/system/params";

    /**
     * 免登录公开只读接口路径（经网关白名单放行，仅返回允许公开的系统参数）
     */
    public static final String PUBLIC_SYSTEM_BASE = "/api/public/system";

    /**
     * 微服务间内部只读字典接口路径（网关不对外暴露）
     */
    public static final String INTERNAL_DICT_BASE = "/internal/system/dict";

    /**
     * 微服务间内部只读系统参数接口路径（网关不对外暴露）
     */
    public static final String INTERNAL_PARAM_BASE = "/internal/system/param";

    private SystemApiPaths() {
    }
}
