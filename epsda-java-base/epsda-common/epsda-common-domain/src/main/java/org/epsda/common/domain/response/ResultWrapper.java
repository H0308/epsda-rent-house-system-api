package org.epsda.common.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.epsda.common.domain.enums.ResultCode;

/**
 * Created with IntelliJ IDEA.
 * Description: 接口统一响应结构
 * Author: EPSDA
 * Date: 2026/11/20
 * Time: 21:39
 * Package Name: org.epsda.common.domain.response
 * Project Name: epsda-java-base
 *
 * @param <T> 响应数据类型
 */
public record ResultWrapper<T>(
        String code,
        String message,
        @JsonInclude(JsonInclude.Include.ALWAYS) T data
) {

    /**
     * 创建携带数据的成功响应。
     *
     * @param data 响应数据
     * @param <T>  响应数据类型
     * @return 成功响应
     */
    public static <T> ResultWrapper<T> success(T data) {
        return new ResultWrapper<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }

    /**
     * 创建无数据的成功响应。
     *
     * @return 成功响应
     */
    public static ResultWrapper<Void> success() {
        return success(null);
    }

    /**
     * 使用指定状态码和空提示创建成功响应。
     */
    public static <T> ResultWrapper<T> success(ResultCode resultCode, T data) {
        if (resultCode != ResultCode.SUCCESS) {
            throw new IllegalArgumentException("成功响应必须使用成功码");
        }
        return new ResultWrapper<>(resultCode.getCode(), "", data);
    }

    /**
     * 使用指定错误码和默认提示创建失败响应。
     *
     * @param resultCode 错误码
     * @param <T>        响应数据类型
     * @return 失败响应
     * @throws IllegalArgumentException 传入成功码时抛出
     */
    public static <T> ResultWrapper<T> fail(ResultCode resultCode) {
        return fail(resultCode, resultCode.getMessage());
    }

    /**
     * 使用系统错误码和空提示创建携带数据的失败响应。
     */
    public static <T> ResultWrapper<T> fail(T data) {
        return fail(ResultCode.SYSTEM_ERROR, "", data);
    }

    /**
     * 使用指定错误码和提示创建无数据的失败响应。
     */
    public static <T> ResultWrapper<T> fail(ResultCode resultCode, String errMsg) {
        return fail(resultCode, errMsg, null);
    }

    /**
     * 使用指定错误码和提示创建携带数据的失败响应。
     */
    public static <T> ResultWrapper<T> fail(ResultCode resultCode, String errMsg, T data) {
        if (resultCode == ResultCode.SUCCESS) {
            throw new IllegalArgumentException("失败响应必须使用错误码");
        }
        return new ResultWrapper<>(resultCode.getCode(), errMsg, data);
    }
}
