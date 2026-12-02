package org.epsda.common.rabbitmq.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Created with IntelliJ IDEA.
 * Description: RabbitMQ 公共模块配置属性
 * Author: EPSDA
 * Date: 2026/11/26
 * Time: 12:30
 * Package Name: org.epsda.common.rabbitmq.config
 * Project Name: epsda-java-base
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "epsda.rabbitmq")
public class RabbitMqProperties {

    /**
     * 是否开启当前模块的 RabbitMQ 自动装配
     */
    private boolean enabled = true;

    /**
     * 消费异常且未显式配置 spring.rabbitmq.listener.simple.default-requeue-rejected 时，默认是否重新入队
     */
    private boolean defaultRequeueRejected = false;

    /**
     * 是否启用默认的 Publisher Confirm 与 Returns 错误日志回调
     */
    private boolean enableDefaultCallbacks = true;
}
