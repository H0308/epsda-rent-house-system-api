package org.epsda.common.mybatisplus.constants;

/**
 * Created with IntelliJ IDEA.
 * Description: MyBatis Plus 公共模块常量定义
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:48
 * Package Name: org.epsda.common.mybatisplus.constants
 * Project Name: epsda-java-base
 */
public final class MybatisPlusConstants {

    /**
     * 实体属性名：创建时间
     */
    public static final String FIELD_CREATE_TIME = "createTime";

    /**
     * 实体属性名：创建人 ID
     */
    public static final String FIELD_CREATE_USER_ID = "createUserId";

    /**
     * 实体属性名：更新时间
     */
    public static final String FIELD_UPDATE_TIME = "updateTime";

    /**
     * 实体属性名：更新人 ID
     */
    public static final String FIELD_UPDATE_USER_ID = "updateUserId";

    /**
     * 逻辑未删除默认值
     */
    public static final long NOT_DELETED = 0L;

    /**
     * 批量虚拟删除 SQL 赋值片段（将逻辑删除列置为主键 ID，兼容联合唯一索引）
     */
    public static final String LOGIC_DELETE_SET_SQL = "deleted = id";

    /**
     * 单页最大查询条数限制
     */
    public static final long DEFAULT_MAX_PAGE_LIMIT = 1000L;

    private MybatisPlusConstants() {
    }
}
