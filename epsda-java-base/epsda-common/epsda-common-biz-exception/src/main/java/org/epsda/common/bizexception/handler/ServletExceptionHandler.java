package org.epsda.common.bizexception.handler;

import cn.dev33.satoken.exception.DisableServiceException;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import jakarta.servlet.http.HttpServletResponse;
import org.epsda.common.bizexception.exception.BusinessException;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.domain.response.ResultWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.ConversionNotSupportedException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Created with IntelliJ IDEA.
 * Description: Servlet 业务异常与 Spring MVC 异常统一处理
 * Author: EPSDA
 * Date: 2026/11/20
 * Time: 22:05
 * Package Name: org.epsda.common.bizexception.handler
 * Project Name: epsda-java-base
 */
@RestControllerAdvice
public class ServletExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ServletExceptionHandler.class);

    /**
     * 处理业务异常，并按错误码对应的 HTTP 状态码写入响应
     *
     * @param exception 业务异常对象
     * @param response  HTTP 响应对象
     * @return 统一失败响应结果
     */
    @ExceptionHandler(BusinessException.class)
    public ResultWrapper<Void> handleBusinessException(BusinessException exception, HttpServletResponse response) {
        ResultCode resultCode = exception.getResultCode();
        response.setStatus(resultCode.httpStatusValue());
        return ResultWrapper.fail(resultCode);
    }

    /**
     * 处理请求参数校验失败异常（返回 HTTP 400）
     *
     * @param e 参数校验异常对象
     * @return 参数非法的统一失败响应结果
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResultWrapper<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        if (LOGGER.isInfoEnabled()) {
            LOGGER.info("出现参数校验异常：{}", resolveValidationMessage(e));
        }
        return ResultWrapper.fail(ResultCode.INVALID_PARAMETER);
    }

    /**
     * 处理请求体不可读、参数类型不匹配或文件上传表单缺失等请求解析异常（返回 HTTP 400）
     *
     * @param e 请求解析异常对象
     * @return 参数非法的统一失败响应结果
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            TypeMismatchException.class,
            MissingServletRequestPartException.class,
            MultipartException.class
    })
    public ResultWrapper<Void> handleInvalidRequest(Exception e) {
        if (LOGGER.isInfoEnabled()) {
            LOGGER.info("出现请求参数解析异常：{}", e.getMessage());
        }
        return ResultWrapper.fail(ResultCode.INVALID_PARAMETER);
    }

    /**
     * 处理上传文件或请求体积超过限制异常（返回 HTTP 413）
     *
     * @param e 上传大小超限异常对象
     * @return 内容过大的统一失败响应结果
     */
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResultWrapper<Void> handleMaxUploadSizeExceeded(MaxUploadSizeExceededException e) {
        if (LOGGER.isInfoEnabled()) {
            LOGGER.info("上传文件大小超出限制：{}", e.getMessage());
        }
        return ResultWrapper.fail(ResultCode.CONTENT_TOO_LARGE);
    }

    /**
     * 处理 Sa-Token 未登录异常（返回 HTTP 401）
     *
     * @return 未认证的统一失败响应结果
     */
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(NotLoginException.class)
    public ResultWrapper<Void> handleNotLoggedIn() {
        return ResultWrapper.fail(ResultCode.UNAUTHENTICATED);
    }

    /**
     * 处理 Sa-Token 无权限、无角色或账号被封禁异常（返回 HTTP 403）
     *
     * @return 无权访问的统一失败响应结果
     */
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler({NotPermissionException.class, NotRoleException.class, DisableServiceException.class})
    public ResultWrapper<Void> handleForbidden() {
        return ResultWrapper.fail(ResultCode.FORBIDDEN);
    }

    /**
     * 处理请求路径或静态资源不存在异常（返回 HTTP 404）
     *
     * @return 资源不存在的统一失败响应结果
     */
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public ResultWrapper<Void> handleResourceNotFound() {
        return ResultWrapper.fail(ResultCode.RESOURCE_NOT_FOUND);
    }

    /**
     * 兜底处理未捕获的系统异常及 Spring MVC 错误响应异常
     *
     * @param exception 捕获的异常对象
     * @param response  HTTP 响应对象
     * @return 对应错误状态码的统一失败响应结果
     */
    @ExceptionHandler({Exception.class, ConversionNotSupportedException.class})
    public ResultWrapper<Void> handleUnexpectedException(Exception exception, HttpServletResponse response) {
        int status = HttpStatus.INTERNAL_SERVER_ERROR.value();
        if (exception instanceof ErrorResponse errorResponse) {
            status = errorResponse.getStatusCode().value();
            errorResponse.getHeaders().forEach((name, values) ->
                    values.forEach(value -> response.addHeader(name, value)));
        }
        if (status >= 500) {
            LOGGER.error("处理 Servlet 请求时发生异常", exception);
        }

        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        return ResultWrapper.fail(ResultCode.forErrorStatus(status));
    }
    
    private String resolveValidationMessage(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        if (fieldError != null) {
            return fieldError.getDefaultMessage();
        }
        ObjectError globalError = e.getBindingResult().getGlobalError();
        if (globalError != null) {
            return globalError.getDefaultMessage();
        }
        return e.getMessage();
    }
}
