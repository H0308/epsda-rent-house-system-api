package org.epsda.system.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created with IntelliJ IDEA.
 * Description: 字典启停状态枚举
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:18
 * Package Name: org.epsda.system.api.enums
 * Project Name: epsda-java-base
 */
@Getter
@AllArgsConstructor
public enum DictStatus {

    /** 禁用 */
    DISABLED(0, "禁用"),
    /** 正常启用 */
    ENABLED(1, "正常");

    private final int code;
    private final String description;

    public static DictStatus fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (DictStatus value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        return null;
    }
}
