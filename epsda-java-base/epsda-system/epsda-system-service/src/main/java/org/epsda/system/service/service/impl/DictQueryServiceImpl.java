package org.epsda.system.service.service.impl;

import lombok.RequiredArgsConstructor;
import org.epsda.common.bizexception.exception.SystemException;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.system.api.vo.DictOptionVO;
import org.epsda.system.service.config.SystemDictProperties;
import org.epsda.system.service.service.DictCacheService;
import org.epsda.system.service.service.DictQueryService;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Created with IntelliJ IDEA.
 * Description: 面向业务消费与跨服务调用的字典只读查询服务实现
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:32
 * Package Name: org.epsda.system.service.service.impl
 * Project Name: epsda-java-base
 */
@Service
@RequiredArgsConstructor
public class DictQueryServiceImpl implements DictQueryService {

    private final DictCacheService dictCacheService;
    private final SystemDictProperties dictProperties;

    @Override
    public List<DictOptionVO> listEnabledOptions(String dictCode) {
        return dictCacheService.listEnabledOptions(dictCode);
    }

    @Override
    public Map<String, List<DictOptionVO>> batchListEnabledOptions(Collection<String> dictCodes) {
        if (CollectionUtils.isEmpty(dictCodes)) {
            return Collections.emptyMap();
        }

        Set<String> normalizedCodes = new LinkedHashSet<>();
        for (String code : dictCodes) {
            if (StringUtils.hasText(code)) {
                normalizedCodes.add(code.trim());
            }
        }
        if (normalizedCodes.isEmpty()) {
            return Collections.emptyMap();
        }
        if (normalizedCodes.size() > dictProperties.resolveMaxBatchCodes()) {
            throw new SystemException(ResultCode.DICT_BATCH_CODE_LIMIT_EXCEEDED);
        }

        return dictCacheService.batchListEnabledOptions(normalizedCodes);
    }

    @Override
    public String getItemLabel(String dictCode, String itemValue) {
        if (!StringUtils.hasText(dictCode) || !StringUtils.hasText(itemValue)) {
            return null;
        }
        String normalizedValue = itemValue.trim();
        for (DictOptionVO option : dictCacheService.listEnabledOptions(dictCode)) {
            if (normalizedValue.equals(option.getValue())) {
                return option.getLabel();
            }
        }
        return null;
    }

    @Override
    public boolean isValidItemValue(String dictCode, String itemValue) {
        if (!StringUtils.hasText(dictCode) || !StringUtils.hasText(itemValue)) {
            return false;
        }
        String normalizedValue = itemValue.trim();
        for (DictOptionVO option : dictCacheService.listEnabledOptions(dictCode)) {
            if (normalizedValue.equals(option.getValue())) {
                return true;
            }
        }
        return false;
    }
}
