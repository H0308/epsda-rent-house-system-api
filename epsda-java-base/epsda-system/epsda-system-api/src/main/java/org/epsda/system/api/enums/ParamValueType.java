package org.epsda.system.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统参数值类型枚举（入库存储枚举名称，用于保存时校验参数值格式）
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 10:00
 * Package Name: org.epsda.system.api.enums
 * Project Name: epsda-java-base
 */
@Getter
@AllArgsConstructor
public enum ParamValueType {

    /** 字符串 */
    STRING("字符串"),
    /** 数字（整数或小数） */
    NUMBER("数字"),
    /** 布尔值（true / false） */
    BOOLEAN("布尔值"),
    /** JSON 文本 */
    JSON("JSON");

    private final String description;
}
