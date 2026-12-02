package org.epsda.system.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.epsda.common.bizexception.exception.SystemException;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.domain.response.PageResult;
import org.epsda.system.api.constants.SystemServiceConstants;
import org.epsda.system.api.dto.DictStatusUpdateRequest;
import org.epsda.system.api.dto.DictTypeCreateRequest;
import org.epsda.system.api.dto.DictTypePageQueryRequest;
import org.epsda.system.api.dto.DictTypeUpdateRequest;
import org.epsda.system.api.enums.DictStatus;
import org.epsda.system.api.vo.DictTypeVO;
import org.epsda.system.service.converter.DictConverter;
import org.epsda.system.service.entity.DictData;
import org.epsda.system.service.entity.DictType;
import org.epsda.system.service.mapper.DictDataMapper;
import org.epsda.system.service.mapper.DictTypeMapper;
import org.epsda.system.service.service.DictCacheService;
import org.epsda.system.service.service.DictTypeService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 字典类型管理服务实现
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:32
 * Package Name: org.epsda.system.service.service.impl
 * Project Name: epsda-java-base
 */
@Service
@RequiredArgsConstructor
public class DictTypeServiceImpl implements DictTypeService {

    private final DictTypeMapper dictTypeMapper;
    private final DictDataMapper dictDataMapper;
    private final DictConverter dictConverter;
    private final DictCacheService dictCacheService;

    @Override
    public PageResult<DictTypeVO> pageDictTypes(DictTypePageQueryRequest query) {
        LambdaQueryWrapper<DictType> wrapper = new LambdaQueryWrapper<DictType>()
                .orderByAsc(DictType::getSort)
                .orderByDesc(DictType::getId);

        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.likeRight(DictType::getDictCode, keyword)
                    .or()
                    .likeRight(DictType::getDictName, keyword));
        }
        if (query.getStatus() != null) {
            wrapper.eq(DictType::getStatus, query.getStatus().getCode());
        }

        Page<DictType> page = dictTypeMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        List<DictTypeVO> records = page.getRecords().stream()
                .map(dictConverter::toDictTypeVO)
                .toList();
        return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    @Override
    public DictTypeVO getDictType(Long id) {
        return dictConverter.toDictTypeVO(requireDictType(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDictType(DictTypeCreateRequest request) {
        String dictCode = request.getDictCode().trim();
        Long count = dictTypeMapper.selectCount(
                new LambdaQueryWrapper<DictType>().eq(DictType::getDictCode, dictCode)
        );
        if (count != null && count > 0L) {
            throw new SystemException(ResultCode.DICT_TYPE_CODE_ALREADY_EXISTS);
        }

        DictType entity = new DictType();
        entity.setDictCode(dictCode);
        entity.setDictName(request.getDictName().trim());
        entity.setStatus(request.getStatus() == null ? DictStatus.ENABLED.getCode() : request.getStatus().getCode());
        entity.setBuiltin(SystemServiceConstants.FLAG_NO);
        entity.setSort(request.getSort() == null ? SystemServiceConstants.DEFAULT_SORT : request.getSort());
        entity.setRemark(request.getRemark() == null ? SystemServiceConstants.EMPTY_STRING : request.getRemark().trim());

        try {
            dictTypeMapper.insert(entity);
        } catch (DuplicateKeyException ex) {
            throw new SystemException(ResultCode.DICT_TYPE_CODE_ALREADY_EXISTS);
        }

        // 清除可能因历史防穿透写入的空值占位
        dictCacheService.evictAfterCommit(dictCode);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDictType(Long id, DictTypeUpdateRequest request) {
        DictType existing = requireDictType(id);
        Integer newStatus = request.getStatus() == null ? existing.getStatus() : request.getStatus().getCode();

        if (isBuiltin(existing) && Integer.valueOf(DictStatus.DISABLED.getCode()).equals(newStatus)) {
            throw new SystemException(ResultCode.DICT_BUILTIN_PROTECTED);
        }

        DictType updateEntity = new DictType();
        updateEntity.setDictName(request.getDictName().trim());
        updateEntity.setStatus(newStatus);
        updateEntity.setSort(request.getSort() == null ? existing.getSort() : request.getSort());
        updateEntity.setRemark(request.getRemark() == null ? existing.getRemark() : request.getRemark().trim());

        dictTypeMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<DictType>().eq(DictType::getId, id)
        );
        dictCacheService.evictAfterCommit(existing.getDictCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDictTypeStatus(Long id, DictStatusUpdateRequest request) {
        DictType existing = requireDictType(id);
        int targetStatus = request.getStatus().getCode();
        if (isBuiltin(existing) && targetStatus == DictStatus.DISABLED.getCode()) {
            throw new SystemException(ResultCode.DICT_BUILTIN_PROTECTED);
        }

        DictType updateEntity = new DictType();
        updateEntity.setStatus(targetStatus);
        dictTypeMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<DictType>().eq(DictType::getId, id)
        );
        dictCacheService.evictAfterCommit(existing.getDictCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDictType(Long id) {
        DictType existing = requireDictType(id);
        if (isBuiltin(existing)) {
            throw new SystemException(ResultCode.DICT_BUILTIN_PROTECTED);
        }

        Long itemCount = dictDataMapper.selectCount(
                new LambdaQueryWrapper<DictData>().eq(DictData::getDictTypeId, id)
        );
        if (itemCount != null && itemCount > 0L) {
            throw new SystemException(ResultCode.DICT_TYPE_HAS_ITEMS);
        }

        dictTypeMapper.deleteById(existing);
        dictCacheService.evictAfterCommit(existing.getDictCode());
    }

    private DictType requireDictType(Long id) {
        DictType dictType = dictTypeMapper.selectById(id);
        if (dictType == null) {
            throw new SystemException(ResultCode.DICT_TYPE_NOT_FOUND);
        }
        return dictType;
    }

    private boolean isBuiltin(DictType dictType) {
        return Integer.valueOf(SystemServiceConstants.FLAG_YES).equals(dictType.getBuiltin());
    }
}
