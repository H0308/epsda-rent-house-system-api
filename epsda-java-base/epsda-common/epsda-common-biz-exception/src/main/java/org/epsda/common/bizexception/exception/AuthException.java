package org.epsda.common.bizexception.exception;

import org.epsda.common.domain.enums.ResultCode;

import java.io.Serial;

/**
 * Created with IntelliJ IDEA.
 * Description: 用户鉴权与 RBAC 模块业务异常，继承自业务异常父类
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 16:05
 * Package Name: org.epsda.common.bizexception.exception
 * Project Name: epsda-java-base
 */
public class AuthException extends BusinessException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 使用鉴权相关错误码构造异常
     *
     * @param resultCode 错误码
     */
    public AuthException(ResultCode resultCode) {
        super(resultCode);
    }
}
