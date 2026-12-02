package org.epsda.system.api.constants;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统基础元数据模块通用业务常量与边界限制
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:18
 * Package Name: org.epsda.system.api.constants
 * Project Name: epsda-java-base
 */
public final class SystemServiceConstants {

    /**
     * 系统基础服务在 Nacos 中的服务名
     */
    public static final String SERVICE_NAME = "epsda-system-service";

    /**
     * 默认分页页码
     */
    public static final long DEFAULT_PAGE_NUM = 1L;

    /**
     * 默认每页记录数
     */
    public static final long DEFAULT_PAGE_SIZE = 10L;

    /**
     * 每页允许的最大记录数
     */
    public static final long MAX_PAGE_SIZE = 100L;

    /**
     * 默认排序号
     */
    public static final int DEFAULT_SORT = 0;

    /**
     * 布尔标记：否（0）
     */
    public static final int FLAG_NO = 0;

    /**
     * 布尔标记：是（1）
     */
    public static final int FLAG_YES = 1;

    /**
     * 默认空字符串
     */
    public static final String EMPTY_STRING = "";

    /**
     * 字典编码正则表达式（小写字母开头，仅允许小写字母、数字与下划线，长度 2-64 位）
     */
    public static final String DICT_CODE_PATTERN = "^[a-z][a-z0-9_]{1,63}$";

    /**
     * 字典编码最大长度
     */
    public static final int DICT_CODE_MAX_LENGTH = 64;

    /**
     * 字典名称与字典项标签/值最大长度
     */
    public static final int DICT_FIELD_MAX_LENGTH = 64;

    /**
     * 备注最大长度
     */
    public static final int REMARK_MAX_LENGTH = 255;

    /**
     * 单次批量查询允许的最大字典编码数量默认值
     */
    public static final int MAX_BATCH_DICT_CODES = 50;

    /**
     * 操作日志按天清理最小保留天数
     */
    public static final int OPER_LOG_MIN_RETENTION_DAYS = 1;

    /**
     * 操作日志按天清理最大保留天数
     */
    public static final int OPER_LOG_MAX_RETENTION_DAYS = 3650;

    /**
     * 操作日志单次批量虚拟删除允许的最大 ID 数量
     */
    public static final int OPER_LOG_MAX_BATCH_DELETE_IDS = 100;

    /**
     * 系统参数键正则表达式（小写字母开头，仅允许小写字母、数字、下划线与点号，长度 2-64 位）
     */
    public static final String PARAM_KEY_PATTERN = "^[a-z][a-z0-9_.]{1,63}$";

    /**
     * 系统参数名称最大长度
     */
    public static final int PARAM_NAME_MAX_LENGTH = 64;

    /**
     * 系统参数值最大长度
     */
    public static final int PARAM_VALUE_MAX_LENGTH = 1024;

    /**
     * 布尔型参数值：真
     */
    public static final String PARAM_BOOLEAN_TRUE = "true";

    /**
     * 布尔型参数值：假
     */
    public static final String PARAM_BOOLEAN_FALSE = "false";

    /**
     * 单次批量查询允许的最大参数键数量默认值
     */
    public static final int MAX_BATCH_PARAM_KEYS = 50;

    private SystemServiceConstants() {
    }
}
