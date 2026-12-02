package org.epsda.system.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.epsda.common.bizexception.exception.SystemException;
import org.epsda.common.core.utils.JsonUtil;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.domain.response.PageResult;
import org.epsda.system.api.constants.SystemServiceConstants;
import org.epsda.system.api.dto.ParamCreateRequest;
import org.epsda.system.api.dto.ParamPageQueryRequest;
import org.epsda.system.api.dto.ParamUpdateRequest;
import org.epsda.system.api.enums.ParamValueType;
import org.epsda.system.api.vo.ParamVO;
import org.epsda.system.service.converter.ParamConverter;
import org.epsda.system.service.entity.SysParam;
import org.epsda.system.service.mapper.SysParamMapper;
import org.epsda.system.service.service.ParamCacheService;
import org.epsda.system.service.service.ParamService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统参数管理服务实现
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 10:00
 * Package Name: org.epsda.system.service.service.impl
 * Project Name: epsda-java-base
 */
@Service
@RequiredArgsConstructor
public class ParamServiceImpl implements ParamService {

    private final SysParamMapper sysParamMapper;
    private final ParamConverter paramConverter;
    private final ParamCacheService paramCacheService;

    @Override
    public PageResult<ParamVO> pageParams(ParamPageQueryRequest query) {
        LambdaQueryWrapper<SysParam> wrapper = new LambdaQueryWrapper<SysParam>()
                .orderByAsc(SysParam::getParamKey);

        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.likeRight(SysParam::getParamKey, keyword)
                    .or()
                    .likeRight(SysParam::getParamName, keyword));
        }
        if (query.getValueType() != null) {
            wrapper.eq(SysParam::getValueType, query.getValueType().name());
        }

        Page<SysParam> page = sysParamMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        List<ParamVO> records = page.getRecords().stream()
                .map(paramConverter::toParamVO)
                .toList();
        return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    @Override
    public ParamVO getParam(Long id) {
        return paramConverter.toParamVO(requireParam(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createParam(ParamCreateRequest request) {
        String paramKey = request.getParamKey().trim();
        String paramValue = request.getParamValue().trim();
        validateValue(request.getValueType(), paramValue);

        Long count = sysParamMapper.selectCount(
                new LambdaQueryWrapper<SysParam>().eq(SysParam::getParamKey, paramKey)
        );
        if (count != null && count > 0L) {
            throw new SystemException(ResultCode.PARAM_KEY_ALREADY_EXISTS);
        }

        SysParam entity = new SysParam();
        entity.setParamKey(paramKey);
        entity.setParamName(request.getParamName().trim());
        entity.setParamValue(paramValue);
        entity.setValueType(request.getValueType().name());
        entity.setBuiltin(SystemServiceConstants.FLAG_NO);
        entity.setRemark(request.getRemark() == null ? SystemServiceConstants.EMPTY_STRING : request.getRemark().trim());

        try {
            sysParamMapper.insert(entity);
        } catch (DuplicateKeyException ex) {
            throw new SystemException(ResultCode.PARAM_KEY_ALREADY_EXISTS);
        }

        // 清除可能因历史防穿透写入的空值占位
        paramCacheService.evictAfterCommit(paramKey);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateParam(Long id, ParamUpdateRequest request) {
        SysParam existing = requireParam(id);
        String paramValue = request.getParamValue().trim();
        validateValue(ParamValueType.valueOf(existing.getValueType()), paramValue);

        SysParam updateEntity = new SysParam();
        updateEntity.setParamName(request.getParamName().trim());
        updateEntity.setParamValue(paramValue);
        updateEntity.setRemark(request.getRemark() == null ? existing.getRemark() : request.getRemark().trim());

        sysParamMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<SysParam>().eq(SysParam::getId, id)
        );
        paramCacheService.evictAfterCommit(existing.getParamKey());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteParam(Long id) {
        SysParam existing = requireParam(id);
        if (Integer.valueOf(SystemServiceConstants.FLAG_YES).equals(existing.getBuiltin())) {
            throw new SystemException(ResultCode.PARAM_BUILTIN_PROTECTED);
        }

        sysParamMapper.deleteById(existing);
        paramCacheService.evictAfterCommit(existing.getParamKey());
    }

    private SysParam requireParam(Long id) {
        SysParam param = sysParamMapper.selectById(id);
        if (param == null) {
            throw new SystemException(ResultCode.PARAM_NOT_FOUND);
        }
        return param;
    }

    /**
     * 按值类型校验参数值格式，不匹配时抛出业务异常
     *
     * @param valueType  参数值类型
     * @param paramValue 已去除首尾空白的参数值
     */
    private void validateValue(ParamValueType valueType, String paramValue) {
        boolean valid = switch (valueType) {
            case STRING -> true;
            case NUMBER -> isNumber(paramValue);
            case BOOLEAN -> SystemServiceConstants.PARAM_BOOLEAN_TRUE.equals(paramValue)
                    || SystemServiceConstants.PARAM_BOOLEAN_FALSE.equals(paramValue);
            case JSON -> isJsonObjectOrArray(paramValue);
        };
        if (!valid) {
            throw new SystemException(ResultCode.PARAM_VALUE_TYPE_MISMATCH);
        }
    }

    private boolean isNumber(String paramValue) {
        try {
            new BigDecimal(paramValue);
            return true;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    private boolean isJsonObjectOrArray(String paramValue) {
        try {
            JsonNode node = JsonUtil.fromJson(paramValue, JsonNode.class);
            return node != null && node.isContainerNode();
        } catch (IllegalStateException ex) {
            return false;
        }
    }
}
