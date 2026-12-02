package org.epsda.common.bizexception.exception;

import org.epsda.common.domain.enums.ResultCode;

import java.io.Serial;

/**
 * Created with IntelliJ IDEA.
 * Description: 接口防重复提交与幂等校验异常，继承自业务异常父类
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 10:00
 * Package Name: org.epsda.common.bizexception.exception
 * Project Name: epsda-java-base
 */
public class IdempotentException extends BusinessException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 使用默认防重错误码构造异常
     */
    public IdempotentException() {
        super(ResultCode.TOO_MANY_REQUESTS);
    }

    /**
     * 使用指定错误码构造异常
     *
     * @param resultCode 错误码
     */
    public IdempotentException(ResultCode resultCode) {
        super(resultCode);
    }
}
