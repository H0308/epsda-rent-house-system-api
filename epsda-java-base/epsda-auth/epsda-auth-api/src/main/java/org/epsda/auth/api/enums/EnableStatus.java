package org.epsda.auth.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created with IntelliJ IDEA.
 * Description: 通用启停状态枚举（适用于账号、角色、权限）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:55
 * Package Name: org.epsda.auth.api.enums
 * Project Name: epsda-java-base
 */
@Getter
@AllArgsConstructor
public enum EnableStatus {

    /** 禁用 */
    DISABLED(0, "禁用"),
    /** 正常启用 */
    ENABLED(1, "正常");

    private final int code;
    private final String description;

    public static EnableStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (EnableStatus value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        return null;
    }
}
