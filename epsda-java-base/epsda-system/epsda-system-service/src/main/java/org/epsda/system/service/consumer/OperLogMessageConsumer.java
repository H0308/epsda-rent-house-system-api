package org.epsda.system.service.consumer;

import lombok.RequiredArgsConstructor;
import org.epsda.common.operlog.constants.OperLogConstants;
import org.epsda.common.operlog.model.OperLogEvent;
import org.epsda.system.service.service.OperLogService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Created with IntelliJ IDEA.
 * Description: 操作日志 RabbitMQ 消费者，接收全站微服务上报的审计事件并异步落库
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:21
 * Package Name: org.epsda.system.service.consumer
 * Project Name: epsda-java-base
 */
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = OperLogConstants.CONFIG_PREFIX, name = "enabled", havingValue = "true")
public class OperLogMessageConsumer {

    private final OperLogService operLogService;

    @RabbitListener(queues = "#{@" + OperLogConstants.QUEUE_BEAN_NAME + ".name}")
    public void onOperLogEvent(OperLogEvent event) {
        operLogService.saveFromEvent(event);
    }
}
