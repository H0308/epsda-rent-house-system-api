package org.epsda.system.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created with IntelliJ IDEA.
 * Description: 字典项前端展示标签语义枚举（与 Element Plus ElTag 类型对齐）
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:18
 * Package Name: org.epsda.system.api.enums
 * Project Name: epsda-java-base
 */
@Getter
@AllArgsConstructor
public enum DictTagType {

    /** 主要 */
    PRIMARY("primary", "主要"),
    /** 成功 */
    SUCCESS("success", "成功"),
    /** 信息 */
    INFO("info", "信息"),
    /** 警告 */
    WARNING("warning", "警告"),
    /** 危险 */
    DANGER("danger", "危险");

    private final String code;
    private final String description;

    public static DictTagType fromCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        String normalized = code.trim();
        for (DictTagType value : values()) {
            if (value.code.equalsIgnoreCase(normalized)) {
                return value;
            }
        }
        return null;
    }
}
