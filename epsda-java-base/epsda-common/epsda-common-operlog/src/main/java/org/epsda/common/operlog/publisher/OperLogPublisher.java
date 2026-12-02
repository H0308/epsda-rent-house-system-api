package org.epsda.common.operlog.publisher;

import org.epsda.common.operlog.model.OperLogEvent;

/**
 * Created with IntelliJ IDEA.
 * Description: 操作日志事件发布抽象接口，支持业务服务按需替换底层投递实现
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:03
 * Package Name: org.epsda.common.operlog.publisher
 * Project Name: epsda-java-base
 */
public interface OperLogPublisher {

    /**
     * 发布一条操作日志事件（实现方应保证异常隔离，不向上抛出打断主业务）
     *
     * @param event 操作日志事件
     */
    void publish(OperLogEvent event);
}
