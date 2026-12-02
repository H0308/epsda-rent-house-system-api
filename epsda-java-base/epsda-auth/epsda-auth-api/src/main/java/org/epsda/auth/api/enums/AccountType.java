package org.epsda.auth.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created with IntelliJ IDEA.
 * Description: 多账号体系类型枚举
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:55
 * Package Name: org.epsda.auth.api.enums
 * Project Name: epsda-java-base
 */
@Getter
@AllArgsConstructor
public enum AccountType {

    /** 管理员账号体系 */
    ADMIN("admin", "管理员"),
    /** 普通用户账号体系 */
    USER("user", "普通用户");

    private final String code;
    private final String description;

    public static AccountType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (AccountType value : values()) {
            if (value.code.equalsIgnoreCase(code)) {
                return value;
            }
        }
        return null;
    }
}
