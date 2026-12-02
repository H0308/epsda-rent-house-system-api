package org.epsda.common.idempotent.enums;

/**
 * Created with IntelliJ IDEA.
 * Description: 接口防重复提交与幂等模式枚举
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 10:00
 * Package Name: org.epsda.common.idempotent.enums
 * Project Name: epsda-java-base
 */
public enum IdempotentMode {

    /**
     * 基于请求参数摘要或 SpEL 业务键的短时间窗防重复提交模式
     */
    REPEAT_SUBMIT,

    /**
     * 预留扩展位：基于客户端 Idempotency-Key 请求头的严格幂等模式
     */
    HEADER_KEY
}
