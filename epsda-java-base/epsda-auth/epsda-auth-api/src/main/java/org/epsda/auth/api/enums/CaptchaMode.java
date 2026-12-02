package org.epsda.auth.api.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created with IntelliJ IDEA.
 * Description: 人机行为验证码触发策略模式枚举
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 11:30
 * Package Name: org.epsda.auth.api.enums
 * Project Name: epsda-java-base
 */
@Getter
@AllArgsConstructor
public enum CaptchaMode {

    /** 始终开启人机验证 */
    ALWAYS("始终开启"),
    /** 按账号/IP 失败风险阈值阶梯触发 */
    RISK_BASED("风险阶梯触发"),
    /** 关闭人机验证 */
    DISABLED("关闭");

    private final String description;
}
