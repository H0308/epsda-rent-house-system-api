package org.epsda.auth.service.service.impl;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.epsda.auth.api.constants.AuthConstants;
import org.epsda.auth.service.config.AuthServiceProperties;
import org.epsda.auth.service.service.SystemParamService;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.domain.response.ResultWrapper;
import org.epsda.system.api.constants.SystemParamKeys;
import org.epsda.system.api.constants.SystemServiceConstants;
import org.epsda.system.api.feign.ParamInternalFeignClient;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Created with IntelliJ IDEA.
 * Description: 鉴权服务读取系统参数服务实现（经 OpenFeign 调用系统服务，参数缺失或调用失败时回退到本服务默认值）
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 14:00
 * Package Name: org.epsda.auth.service.service.impl
 * Project Name: epsda-java-base
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SystemParamServiceImpl implements SystemParamService {

    private final ParamInternalFeignClient paramInternalFeignClient;
    private final AuthServiceProperties properties;

    @Override
    public String getDefaultAvatarUrl() {
        return getValueOrDefault(SystemParamKeys.DEFAULT_AVATAR_URL, properties.resolveDefaultAvatarUrl());
    }

    @Override
    public boolean isUserRegisterEnabled() {
        String value = getValueOrDefault(
                SystemParamKeys.USER_REGISTER_ENABLED, SystemServiceConstants.PARAM_BOOLEAN_TRUE);
        return !SystemServiceConstants.PARAM_BOOLEAN_FALSE.equals(value);
    }

    @Override
    public MailTemplate getMailTemplate(String templateKey, String defaultTemplate, String requiredVar) {
        Map<String, String> values = batchGetValues(List.of(SystemParamKeys.SITE_NAME, templateKey));

        String siteName = values.get(SystemParamKeys.SITE_NAME);
        if (StringUtils.hasText(siteName)) {
            siteName = siteName.trim();
        } else {
            log.warn("系统参数 {} 未配置或为空，使用默认值", SystemParamKeys.SITE_NAME);
            siteName = AuthConstants.DEFAULT_SITE_NAME;
        }

        String template = values.get(templateKey);
        String requiredPlaceholder = String.format(AuthConstants.MAIL_PLACEHOLDER_FORMAT, requiredVar);
        if (!StringUtils.hasText(template) || !template.contains(requiredPlaceholder)) {
            log.warn("邮件模板参数 {} 未配置、为空或缺少占位符 {}，使用内置默认模板", templateKey, requiredPlaceholder);
            template = defaultTemplate;
        }
        return new MailTemplate(siteName, template);
    }

    /**
     * 读取系统参数值，参数不存在、值为空白或调用系统服务失败时返回默认值
     *
     * @param paramKey     参数键
     * @param defaultValue 默认值
     * @return 参数值或默认值
     */
    private String getValueOrDefault(String paramKey, String defaultValue) {
        try {
            ResultWrapper<String> result = paramInternalFeignClient.getValue(paramKey);
            if (result != null
                    && ResultCode.SUCCESS.getCode().equals(result.code())
                    && StringUtils.hasText(result.data())) {
                return result.data().trim();
            }
            log.warn("系统参数 {} 未配置或为空，使用默认值", paramKey);
        } catch (FeignException ex) {
            log.warn("读取系统参数 {} 失败，使用默认值，原因：{}", paramKey, ex.getMessage());
        }
        return defaultValue;
    }

    /**
     * 批量读取系统参数值，调用系统服务失败时返回空映射
     *
     * @param paramKeys 参数键列表
     * @return 参数键与参数值映射（不存在的参数键不出现在映射中）
     */
    private Map<String, String> batchGetValues(List<String> paramKeys) {
        try {
            ResultWrapper<Map<String, String>> result = paramInternalFeignClient.batchGetValues(paramKeys);
            if (result != null && ResultCode.SUCCESS.getCode().equals(result.code()) && result.data() != null) {
                return result.data();
            }
            log.warn("批量读取系统参数 {} 未返回有效结果，使用默认值", paramKeys);
        } catch (FeignException ex) {
            log.warn("批量读取系统参数 {} 失败，使用默认值，原因：{}", paramKeys, ex.getMessage());
        }
        return Collections.emptyMap();
    }
}
