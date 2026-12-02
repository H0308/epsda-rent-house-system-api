package org.epsda.system.service.service;

import org.epsda.common.domain.response.PageResult;
import org.epsda.common.operlog.model.OperLogEvent;
import org.epsda.system.api.dto.OperLogBatchDeleteRequest;
import org.epsda.system.api.dto.OperLogCleanRequest;
import org.epsda.system.api.dto.OperLogPageQueryRequest;
import org.epsda.system.api.vo.OperLogDetailVO;
import org.epsda.system.api.vo.OperLogPageVO;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统操作日志消费落库与管理端查询清理服务接口
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:19
 * Package Name: org.epsda.system.service.service
 * Project Name: epsda-java-base
 */
public interface OperLogService {

    /**
     * 幂等落库来自 RabbitMQ 的操作日志事件
     *
     * @param event 操作日志事件
     */
    void saveFromEvent(OperLogEvent event);

    /**
     * 分页查询操作日志轻量列表（排除大文本报文列）
     *
     * @param query 分页与筛选参数
     * @return 操作日志分页结果
     */
    PageResult<OperLogPageVO> pageOperLogs(OperLogPageQueryRequest query);

    /**
     * 根据主键查询操作日志完整详情
     *
     * @param id 操作日志 ID
     * @return 完整详情视图对象
     */
    OperLogDetailVO getOperLogDetail(Long id);

    /**
     * 虚拟删除单条操作日志
     *
     * @param id 操作日志 ID
     */
    void deleteOperLog(Long id);

    /**
     * 批量虚拟删除指定 ID 集合的操作日志
     *
     * @param request 批量删除请求
     * @return 实际删除条数
     */
    int batchDeleteOperLogs(OperLogBatchDeleteRequest request);

    /**
     * 按保留天数虚拟清理历史操作日志（虚拟删除早于当前时间减去保留天数的记录）
     *
     * @param request 清理请求
     * @return 实际清理条数
     */
    int cleanOperLogsBeforeDays(OperLogCleanRequest request);
}
