package org.epsda.common.domain.constants;

/**
 * Created with IntelliJ IDEA.
 * Description: 公共核心模块常量定义
 * Author: EPSDA
 * Date: 2026/11/19
 * Time: 19:02
 * Package Name: org.epsda.common.domain.constants
 * Project Name: epsda-java-base
 */
public record CoreConstants() {

    /**
     * 标准日期时间格式
     */
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /**
     * 标准日期格式
     */
    public static final String DATE_PATTERN = "yyyy-MM-dd";

    /**
     * 标准时间格式
     */
    public static final String TIME_PATTERN = "HH:mm:ss";

    /**
     * HMAC 签名算法名称
     */
    public static final String HMAC_SHA256 = "HmacSHA256";

    /**
     * HMAC 签名原文各字段之间的分隔符
     */
    public static final String PAYLOAD_DELIMITER = "\n";
}
