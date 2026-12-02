package org.epsda.common.operlog.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created with IntelliJ IDEA.
 * Description: 操作日志业务操作类型枚举
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:00
 * Package Name: org.epsda.common.operlog.enums
 * Project Name: epsda-java-base
 */
@Getter
@AllArgsConstructor
public enum OperType {

    /** 新增数据 */
    CREATE("CREATE", "新增"),
    /** 修改数据 */
    UPDATE("UPDATE", "修改"),
    /** 删除数据 */
    DELETE("DELETE", "删除"),
    /** 启用或禁用状态变更 */
    STATUS("STATUS", "启停"),
    /** 分配角色或权限授权 */
    GRANT("GRANT", "授权"),
    /** 账号登录 */
    LOGIN("LOGIN", "登录"),
    /** 账号登出 */
    LOGOUT("LOGOUT", "登出"),
    /** 账号注册 */
    REGISTER("REGISTER", "注册"),
    /** 文件上传 */
    UPLOAD("UPLOAD", "上传"),
    /** 缓存清理或预热 */
    CACHE("CACHE", "缓存维护"),
    /** 批量或历史数据清理 */
    CLEAN("CLEAN", "清理"),
    /** 数据导出 */
    EXPORT("EXPORT", "导出"),
    /** 数据导入 */
    IMPORT("IMPORT", "导入"),
    /** 其他操作 */
    OTHER("OTHER", "其他");

    private final String code;
    private final String label;
}
