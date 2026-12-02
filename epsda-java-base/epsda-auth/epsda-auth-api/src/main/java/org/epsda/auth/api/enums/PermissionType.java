package org.epsda.auth.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created with IntelliJ IDEA.
 * Description: 权限资源类型枚举
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:55
 * Package Name: org.epsda.auth.api.enums
 * Project Name: epsda-java-base
 */
@Getter
@AllArgsConstructor
public enum PermissionType {

    /** 目录 */
    DIRECTORY(1, "目录"),
    /** 菜单 */
    MENU(2, "菜单"),
    /** 按钮或接口权限 */
    BUTTON(3, "按钮或接口");

    private final int code;
    private final String description;

    public static PermissionType fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (PermissionType value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        return null;
    }
}
