package org.epsda.common.bizexception.exception;

import org.epsda.common.domain.enums.ResultCode;

import java.io.Serial;
import java.util.Objects;

/**
 * Created with IntelliJ IDEA.
 * Description: 业务异常父类
 * Author: EPSDA
 * Date: 2026/11/20
 * Time: 22:05
 * Package Name: org.epsda.common.bizexception.exception
 * Project Name: epsda-java-base
 */
public class BusinessException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final ResultCode resultCode;

    public BusinessException(ResultCode resultCode) {
        super(Objects.requireNonNull(resultCode, "业务异常必须提供错误码").getMessage());
        if (resultCode == ResultCode.SUCCESS) {
            throw new IllegalArgumentException("业务异常必须使用错误码");
        }
        this.resultCode = resultCode;
    }

    public ResultCode getResultCode() {
        return resultCode;
    }
}
