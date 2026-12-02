package org.epsda.common.operlog.annotation;

import org.epsda.common.operlog.constants.OperLogConstants;
import org.epsda.common.operlog.enums.OperType;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Created with IntelliJ IDEA.
 * Description: 操作日志采集注解，标注于控制器接口方法上以异步记录审计事件
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:01
 * Package Name: org.epsda.common.operlog.annotation
 * Project Name: epsda-java-base
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperLog {

    /**
     * 所属业务模块名称（例如「角色管理」「字典类型管理」「用户认证」）
     */
    String module();

    /**
     * 操作说明；留空时自动尝试读取方法上 Swagger {@code @Operation(summary)}，仍为空则回退方法名
     */
    String title() default OperLogConstants.EMPTY_STRING;

    /**
     * 业务操作类型
     */
    OperType type() default OperType.OTHER;

    /**
     * 是否采集脱敏后的请求入参
     */
    boolean saveRequest() default true;

    /**
     * 是否采集脱敏后的响应摘要（默认关闭，防止大列表或敏感返回膨胀日志存储）
     */
    boolean saveResponse() default false;
}
