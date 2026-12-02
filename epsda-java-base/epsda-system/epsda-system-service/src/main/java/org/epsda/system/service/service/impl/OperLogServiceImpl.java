package org.epsda.system.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.epsda.common.bizexception.exception.SystemException;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.domain.response.PageResult;
import org.epsda.common.mybatisplus.constants.MybatisPlusConstants;
import org.epsda.common.operlog.constants.OperLogConstants;
import org.epsda.common.operlog.enums.OperType;
import org.epsda.common.operlog.model.OperLogEvent;
import org.epsda.system.api.constants.SystemServiceConstants;
import org.epsda.system.api.dto.OperLogBatchDeleteRequest;
import org.epsda.system.api.dto.OperLogCleanRequest;
import org.epsda.system.api.dto.OperLogPageQueryRequest;
import org.epsda.system.api.vo.OperLogDetailVO;
import org.epsda.system.api.vo.OperLogPageVO;
import org.epsda.system.service.converter.OperLogConverter;
import org.epsda.system.service.entity.OperLog;
import org.epsda.system.service.mapper.OperLogMapper;
import org.epsda.system.service.service.OperLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统操作日志消费落库与管理端查询清理服务实现
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:20
 * Package Name: org.epsda.system.service.service.impl
 * Project Name: epsda-java-base
 */
@Service
@RequiredArgsConstructor
public class OperLogServiceImpl implements OperLogService {

    private static final Logger LOGGER = LoggerFactory.getLogger(OperLogServiceImpl.class);

    private final OperLogMapper operLogMapper;
    private final OperLogConverter operLogConverter;

    @Override
    public void saveFromEvent(OperLogEvent event) {
        if (event == null) {
            return;
        }
        OperLog entity = operLogConverter.toEntity(event);
        normalizeForInsert(entity);
        try {
            operLogMapper.insert(entity);
        } catch (DuplicateKeyException ex) {
            LOGGER.debug("忽略重复消费的操作日志事件，eventId={}", entity.getEventId());
        }
    }

    @Override
    public PageResult<OperLogPageVO> pageOperLogs(OperLogPageQueryRequest query) {
        LambdaQueryWrapper<OperLog> wrapper = new LambdaQueryWrapper<OperLog>()
                .select(
                        OperLog::getId,
                        OperLog::getTraceId,
                        OperLog::getServiceName,
                        OperLog::getModule,
                        OperLog::getTitle,
                        OperLog::getOperType,
                        OperLog::getOperatorType,
                        OperLog::getOperatorId,
                        OperLog::getOperatorAccount,
                        OperLog::getOperatorName,
                        OperLog::getRequestMethod,
                        OperLog::getRequestUri,
                        OperLog::getClientIp,
                        OperLog::getStatus,
                        OperLog::getErrorCode,
                        OperLog::getCostMs,
                        OperLog::getOperateTime
                )
                .orderByDesc(OperLog::getOperateTime, OperLog::getId);

        if (StringUtils.hasText(query.getServiceName())) {
            wrapper.eq(OperLog::getServiceName, query.getServiceName().trim());
        }
        if (StringUtils.hasText(query.getModule())) {
            wrapper.likeRight(OperLog::getModule, query.getModule().trim());
        }
        if (StringUtils.hasText(query.getOperType())) {
            wrapper.eq(OperLog::getOperType, query.getOperType().trim());
        }
        if (StringUtils.hasText(query.getOperatorType())) {
            wrapper.eq(OperLog::getOperatorType, query.getOperatorType().trim());
        }
        if (query.getOperatorId() != null) {
            wrapper.eq(OperLog::getOperatorId, query.getOperatorId());
        }
        if (StringUtils.hasText(query.getOperatorKeyword())) {
            String keyword = query.getOperatorKeyword().trim();
            wrapper.and(w -> w.likeRight(OperLog::getOperatorAccount, keyword)
                    .or()
                    .likeRight(OperLog::getOperatorName, keyword));
        }
        if (query.getStatus() != null) {
            wrapper.eq(OperLog::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getTraceId())) {
            wrapper.eq(OperLog::getTraceId, query.getTraceId().trim());
        }
        if (query.getStartTime() != null) {
            wrapper.ge(OperLog::getOperateTime, query.getStartTime());
        }
        if (query.getEndTime() != null) {
            wrapper.le(OperLog::getOperateTime, query.getEndTime());
        }

        Page<OperLog> page = operLogMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        List<OperLogPageVO> records = page.getRecords().stream()
                .map(operLogConverter::toPageVO)
                .toList();
        return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    @Override
    public OperLogDetailVO getOperLogDetail(Long id) {
        return operLogConverter.toDetailVO(requireOperLog(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOperLog(Long id) {
        OperLog existing = requireOperLog(id);
        operLogMapper.deleteById(existing);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchDeleteOperLogs(OperLogBatchDeleteRequest request) {
        if (request == null || request.getIds() == null || request.getIds().isEmpty()) {
            throw new SystemException(ResultCode.OPER_LOG_DELETE_IDS_EMPTY);
        }
        Set<Long> uniqueIds = new LinkedHashSet<>(request.getIds());
        return operLogMapper.update(
                new OperLog(),
                new LambdaUpdateWrapper<OperLog>()
                        .in(OperLog::getId, uniqueIds)
                        .setSql(MybatisPlusConstants.LOGIC_DELETE_SET_SQL)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cleanOperLogsBeforeDays(OperLogCleanRequest request) {
        if (request == null || request.getRetentionDays() == null
                || request.getRetentionDays() < SystemServiceConstants.OPER_LOG_MIN_RETENTION_DAYS
                || request.getRetentionDays() > SystemServiceConstants.OPER_LOG_MAX_RETENTION_DAYS) {
            throw new SystemException(ResultCode.OPER_LOG_CLEAN_DAYS_INVALID);
        }
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(request.getRetentionDays());
        return operLogMapper.update(
                new OperLog(),
                new LambdaUpdateWrapper<OperLog>()
                        .lt(OperLog::getOperateTime, cutoffTime)
                        .setSql(MybatisPlusConstants.LOGIC_DELETE_SET_SQL)
        );
    }

    private OperLog requireOperLog(Long id) {
        OperLog operLog = operLogMapper.selectById(id);
        if (operLog == null) {
            throw new SystemException(ResultCode.OPER_LOG_NOT_FOUND);
        }
        return operLog;
    }

    private void normalizeForInsert(OperLog entity) {
        if (!StringUtils.hasText(entity.getEventId())) {
            entity.setEventId(UUID.randomUUID().toString());
        }
        entity.setTraceId(safeString(entity.getTraceId()));
        entity.setServiceName(safeString(entity.getServiceName()));
        entity.setModule(safeString(entity.getModule()));
        entity.setTitle(safeString(entity.getTitle()));
        entity.setOperType(StringUtils.hasText(entity.getOperType())
                ? entity.getOperType()
                : OperType.OTHER.getCode());
        entity.setOperatorType(StringUtils.hasText(entity.getOperatorType())
                ? entity.getOperatorType()
                : OperLogConstants.OPERATOR_TYPE_ANONYMOUS);
        entity.setOperatorAccount(safeString(entity.getOperatorAccount()));
        entity.setOperatorName(safeString(entity.getOperatorName()));
        entity.setRequestMethod(safeString(entity.getRequestMethod()));
        entity.setRequestUri(safeString(entity.getRequestUri()));
        entity.setMethodName(safeString(entity.getMethodName()));
        entity.setClientIp(safeString(entity.getClientIp()));
        entity.setUserAgent(safeString(entity.getUserAgent()));
        entity.setErrorCode(safeString(entity.getErrorCode()));
        entity.setErrorMessage(safeString(entity.getErrorMessage()));
        if (entity.getStatus() == null) {
            entity.setStatus(OperLogConstants.STATUS_SUCCESS);
        }
        if (entity.getCostMs() == null || entity.getCostMs() < 0L) {
            entity.setCostMs(0L);
        }
        if (entity.getOperateTime() == null) {
            entity.setOperateTime(LocalDateTime.now());
        }
    }

    private String safeString(String value) {
        return value == null ? SystemServiceConstants.EMPTY_STRING : value;
    }
}
