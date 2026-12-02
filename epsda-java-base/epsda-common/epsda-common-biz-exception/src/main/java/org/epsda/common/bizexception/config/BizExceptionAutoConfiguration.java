package org.epsda.common.bizexception.config;

import org.epsda.common.bizexception.handler.ServletExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;

/**
 * Created with IntelliJ IDEA.
 * Description: Servlet 全局业务异常处理器自动装配配置类
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 13:00
 * Package Name: org.epsda.common.bizexception.config
 * Project Name: epsda-java-base
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class BizExceptionAutoConfiguration {

    /**
     * 注册默认的 Servlet 全局异常处理器，业务服务可通过自定义同类 Bean 覆盖默认实现
     *
     * @return Servlet 全局异常处理器
     */
    @Bean
    @ConditionalOnMissingBean(ServletExceptionHandler.class)
    public ServletExceptionHandler servletExceptionHandler() {
        return new ServletExceptionHandler();
    }
}
