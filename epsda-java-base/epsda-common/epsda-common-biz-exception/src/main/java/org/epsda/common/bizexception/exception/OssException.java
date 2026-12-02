package org.epsda.common.bizexception.exception;

import java.io.Serial;

/**
 * Created with IntelliJ IDEA.
 * Description: 阿里云 OSS 操作异常，继承自运行时异常，与业务异常父类解耦
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 14:13
 * Package Name: org.epsda.common.bizexception.exception
 * Project Name: epsda-java-base
 */
public class OssException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 可选的 OSS 错误码（如阿里云 SDK 返回的 ErrorCode）
     */
    private final String code;

    /**
     * 使用错误消息构造异常
     *
     * @param message 错误描述
     */
    public OssException(String message) {
        super(message);
        this.code = null;
    }

    /**
     * 使用错误消息与原始异常构造异常
     *
     * @param message 错误描述
     * @param cause   原始异常
     */
    public OssException(String message, Throwable cause) {
        super(message, cause);
        this.code = null;
    }

    /**
     * 使用错误码与错误消息构造异常
     *
     * @param code    错误码
     * @param message 错误描述
     */
    public OssException(String code, String message) {
        super(message);
        this.code = code;
    }

    /**
     * 使用错误码、错误消息与原始异常构造异常
     *
     * @param code    错误码
     * @param message 错误描述
     * @param cause   原始异常
     */
    public OssException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    /**
     * 获取 OSS 错误码
     *
     * @return 错误码，未指定时返回 {@code null}
     */
    public String getCode() {
        return code;
    }
}
