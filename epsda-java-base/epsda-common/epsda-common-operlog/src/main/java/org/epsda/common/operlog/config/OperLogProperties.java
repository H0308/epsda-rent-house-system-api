package org.epsda.common.operlog.config;

import lombok.Data;
import org.epsda.common.operlog.constants.OperLogConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 操作日志采集模块外部化配置属性
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:02
 * Package Name: org.epsda.common.operlog.config
 * Project Name: epsda-java-base
 */
@Data
@ConfigurationProperties(prefix = OperLogConstants.CONFIG_PREFIX)
public class OperLogProperties {

    /**
     * 是否启用操作日志采集与 RabbitMQ 队列声明（默认关闭，业务服务显式开启）
     */
    private boolean enabled = false;

    /**
     * 操作日志 RabbitMQ 持久队列名称
     */
    private String queue = OperLogConstants.DEFAULT_QUEUE_NAME;

    /**
     * 是否通过公共异步线程池投递至 RabbitMQ，隔离 MQ 网络抖动
     */
    private boolean asyncPublish = true;

    /**
     * 请求参数 JSON 最大保留字符数
     */
    private int maxParamLength = OperLogConstants.DEFAULT_MAX_PARAM_LENGTH;

    /**
     * 响应结果 JSON 最大保留字符数
     */
    private int maxResultLength = OperLogConstants.DEFAULT_MAX_RESULT_LENGTH;

    /**
     * 异常摘要最大保留字符数
     */
    private int maxErrorLength = OperLogConstants.DEFAULT_MAX_ERROR_LENGTH;

    /**
     * 需要统一掩码脱敏的字段名列表（不区分大小写与下划线）
     */
    private List<String> sensitiveFields = new ArrayList<>(OperLogConstants.DEFAULT_SENSITIVE_FIELDS);
}
