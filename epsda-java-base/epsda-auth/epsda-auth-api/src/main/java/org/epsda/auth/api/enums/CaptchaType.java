package org.epsda.auth.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created with IntelliJ IDEA.
 * Description: 人机行为验证码形态枚举
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 11:30
 * Package Name: org.epsda.auth.api.enums
 * Project Name: epsda-java-base
 */
@Getter
@AllArgsConstructor
public enum CaptchaType {

    /** 滑动拼图验证码 */
    SLIDER("SLIDER", "滑动拼图");

    private final String code;
    private final String description;
}
