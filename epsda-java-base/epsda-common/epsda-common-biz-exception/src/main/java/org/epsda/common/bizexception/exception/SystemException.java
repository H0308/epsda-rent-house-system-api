package org.epsda.common.bizexception.exception;

import org.epsda.common.domain.enums.ResultCode;

import java.io.Serial;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统基础元数据模块业务异常，继承自业务异常父类
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:15
 * Package Name: org.epsda.common.bizexception.exception
 * Project Name: epsda-java-base
 */
public class SystemException extends BusinessException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 使用系统基础模块相关错误码构造异常
     *
     * @param resultCode 错误码
     */
    public SystemException(ResultCode resultCode) {
        super(resultCode);
    }
}
