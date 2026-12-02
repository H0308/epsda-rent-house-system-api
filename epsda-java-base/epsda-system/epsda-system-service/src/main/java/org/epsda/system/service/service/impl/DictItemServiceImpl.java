package org.epsda.system.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.epsda.common.bizexception.exception.SystemException;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.domain.response.PageResult;
import org.epsda.system.api.constants.SystemServiceConstants;
import org.epsda.system.api.dto.DictItemCreateRequest;
import org.epsda.system.api.dto.DictItemPageQueryRequest;
import org.epsda.system.api.dto.DictItemUpdateRequest;
import org.epsda.system.api.dto.DictStatusUpdateRequest;
import org.epsda.system.api.enums.DictStatus;
import org.epsda.system.api.vo.DictItemVO;
import org.epsda.system.service.converter.DictConverter;
import org.epsda.system.service.entity.DictData;
import org.epsda.system.service.entity.DictType;
import org.epsda.system.service.mapper.DictDataMapper;
import org.epsda.system.service.mapper.DictTypeMapper;
import org.epsda.system.service.service.DictCacheService;
import org.epsda.system.service.service.DictItemService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 字典项管理服务实现
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:32
 * Package Name: org.epsda.system.service.service.impl
 * Project Name: epsda-java-base
 */
@Service
@RequiredArgsConstructor
public class DictItemServiceImpl implements DictItemService {

    private final DictDataMapper dictDataMapper;
    private final DictTypeMapper dictTypeMapper;
    private final DictConverter dictConverter;
    private final DictCacheService dictCacheService;

    @Override
    public PageResult<DictItemVO> pageDictItems(DictItemPageQueryRequest query) {
        DictType dictType = requireDictType(query.getDictTypeId());

        LambdaQueryWrapper<DictData> wrapper = new LambdaQueryWrapper<DictData>()
                .eq(DictData::getDictTypeId, query.getDictTypeId())
                .orderByAsc(DictData::getSort, DictData::getId);

        if (StringUtils.hasText(query.getKeyword())) {
            String keyword = query.getKeyword().trim();
            wrapper.and(w -> w.likeRight(DictData::getItemLabel, keyword)
                    .or()
                    .likeRight(DictData::getItemValue, keyword));
        }
        if (query.getStatus() != null) {
            wrapper.eq(DictData::getStatus, query.getStatus().getCode());
        }

        Page<DictData> page = dictDataMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        List<DictItemVO> records = page.getRecords().stream()
                .map(item -> toDictItemVO(item, dictType.getDictCode()))
                .toList();
        return new PageResult<>(page.getCurrent(), page.getSize(), page.getTotal(), records);
    }

    @Override
    public List<DictItemVO> listDictItemsByTypeId(Long dictTypeId) {
        DictType dictType = requireDictType(dictTypeId);
        List<DictData> items = dictDataMapper.selectList(
                new LambdaQueryWrapper<DictData>()
                        .eq(DictData::getDictTypeId, dictTypeId)
                        .orderByAsc(DictData::getSort, DictData::getId)
        );
        return items.stream()
                .map(item -> toDictItemVO(item, dictType.getDictCode()))
                .toList();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDictItem(DictItemCreateRequest request) {
        DictType dictType = requireDictType(request.getDictTypeId());
        String itemValue = request.getItemValue().trim();

        Long count = dictDataMapper.selectCount(
                new LambdaQueryWrapper<DictData>()
                        .eq(DictData::getDictTypeId, dictType.getId())
                        .eq(DictData::getItemValue, itemValue)
        );
        if (count != null && count > 0L) {
            throw new SystemException(ResultCode.DICT_ITEM_VALUE_ALREADY_EXISTS);
        }

        boolean isDefault = Boolean.TRUE.equals(request.getDefaultItem());
        if (isDefault) {
            clearOtherDefaultFlags(dictType.getId(), null);
        }

        DictData entity = new DictData();
        entity.setDictTypeId(dictType.getId());
        entity.setItemLabel(request.getItemLabel().trim());
        entity.setItemValue(itemValue);
        entity.setTagType(request.getTagType() == null ? SystemServiceConstants.EMPTY_STRING : request.getTagType().getCode());
        entity.setDefaultFlag(isDefault ? SystemServiceConstants.FLAG_YES : SystemServiceConstants.FLAG_NO);
        entity.setSort(request.getSort() == null ? SystemServiceConstants.DEFAULT_SORT : request.getSort());
        entity.setStatus(request.getStatus() == null ? DictStatus.ENABLED.getCode() : request.getStatus().getCode());
        entity.setRemark(request.getRemark() == null ? SystemServiceConstants.EMPTY_STRING : request.getRemark().trim());

        try {
            dictDataMapper.insert(entity);
        } catch (DuplicateKeyException ex) {
            throw new SystemException(ResultCode.DICT_ITEM_VALUE_ALREADY_EXISTS);
        }

        dictCacheService.evictAfterCommit(dictType.getDictCode());
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDictItem(Long id, DictItemUpdateRequest request) {
        DictData existing = requireDictItem(id);
        DictType dictType = requireDictType(existing.getDictTypeId());
        String newItemValue = request.getItemValue().trim();

        Long duplicateCount = dictDataMapper.selectCount(
                new LambdaQueryWrapper<DictData>()
                        .eq(DictData::getDictTypeId, existing.getDictTypeId())
                        .eq(DictData::getItemValue, newItemValue)
                        .ne(DictData::getId, id)
        );
        if (duplicateCount != null && duplicateCount > 0L) {
            throw new SystemException(ResultCode.DICT_ITEM_VALUE_ALREADY_EXISTS);
        }

        Integer targetDefaultFlag = existing.getDefaultFlag();
        if (request.getDefaultItem() != null) {
            boolean isDefault = request.getDefaultItem();
            if (isDefault) {
                clearOtherDefaultFlags(existing.getDictTypeId(), id);
            }
            targetDefaultFlag = isDefault ? SystemServiceConstants.FLAG_YES : SystemServiceConstants.FLAG_NO;
        }

        DictData updateEntity = new DictData();
        updateEntity.setItemLabel(request.getItemLabel().trim());
        updateEntity.setItemValue(newItemValue);
        updateEntity.setTagType(request.getTagType() == null ? SystemServiceConstants.EMPTY_STRING : request.getTagType().getCode());
        updateEntity.setDefaultFlag(targetDefaultFlag);
        updateEntity.setSort(request.getSort() == null ? existing.getSort() : request.getSort());
        updateEntity.setStatus(request.getStatus() == null ? existing.getStatus() : request.getStatus().getCode());
        updateEntity.setRemark(request.getRemark() == null ? existing.getRemark() : request.getRemark().trim());

        try {
            dictDataMapper.update(
                    updateEntity,
                    new LambdaUpdateWrapper<DictData>().eq(DictData::getId, id)
            );
        } catch (DuplicateKeyException ex) {
            throw new SystemException(ResultCode.DICT_ITEM_VALUE_ALREADY_EXISTS);
        }

        dictCacheService.evictAfterCommit(dictType.getDictCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDictItemStatus(Long id, DictStatusUpdateRequest request) {
        DictData existing = requireDictItem(id);
        DictType dictType = requireDictType(existing.getDictTypeId());

        DictData updateEntity = new DictData();
        updateEntity.setStatus(request.getStatus().getCode());
        dictDataMapper.update(
                updateEntity,
                new LambdaUpdateWrapper<DictData>().eq(DictData::getId, id)
        );

        dictCacheService.evictAfterCommit(dictType.getDictCode());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDictItem(Long id) {
        DictData existing = requireDictItem(id);
        DictType dictType = requireDictType(existing.getDictTypeId());

        dictDataMapper.deleteById(existing);
        dictCacheService.evictAfterCommit(dictType.getDictCode());
    }

    private void clearOtherDefaultFlags(Long dictTypeId, Long excludeItemId) {
        DictData resetEntity = new DictData();
        resetEntity.setDefaultFlag(SystemServiceConstants.FLAG_NO);
        LambdaUpdateWrapper<DictData> wrapper = new LambdaUpdateWrapper<DictData>()
                .eq(DictData::getDictTypeId, dictTypeId)
                .eq(DictData::getDefaultFlag, SystemServiceConstants.FLAG_YES);
        if (excludeItemId != null) {
            wrapper.ne(DictData::getId, excludeItemId);
        }
        dictDataMapper.update(resetEntity, wrapper);
    }

    private DictItemVO toDictItemVO(DictData entity, String dictCode) {
        DictItemVO vo = dictConverter.toDictItemVO(entity);
        vo.setDictCode(dictCode);
        return vo;
    }

    private DictType requireDictType(Long dictTypeId) {
        DictType dictType = dictTypeMapper.selectById(dictTypeId);
        if (dictType == null) {
            throw new SystemException(ResultCode.DICT_TYPE_NOT_FOUND);
        }
        return dictType;
    }

    private DictData requireDictItem(Long itemId) {
        DictData item = dictDataMapper.selectById(itemId);
        if (item == null) {
            throw new SystemException(ResultCode.DICT_ITEM_NOT_FOUND);
        }
        return item;
    }
}
