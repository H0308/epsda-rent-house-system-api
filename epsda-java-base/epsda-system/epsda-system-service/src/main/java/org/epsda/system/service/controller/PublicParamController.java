package org.epsda.system.service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.epsda.common.domain.response.ResultWrapper;
import org.epsda.system.api.constants.SystemApiPaths;
import org.epsda.system.api.constants.SystemParamKeys;
import org.epsda.system.service.service.ParamCacheService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Created with IntelliJ IDEA.
 * Description: 免登录公开只读系统参数接口（仅返回 SystemParamKeys.PUBLIC_KEYS 白名单内的参数）
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 15:00
 * Package Name: org.epsda.system.service.controller
 * Project Name: epsda-java-base
 */
@Tag(name = "公开系统参数", description = "免登录读取允许公开给前端的系统参数")
@SecurityRequirements
@RestController
@RequestMapping(SystemApiPaths.PUBLIC_SYSTEM_BASE)
@RequiredArgsConstructor
public class PublicParamController {

    private final ParamCacheService paramCacheService;

    @Operation(summary = "查询公开系统参数", description = "返回参数键与参数值映射，未配置的参数不出现在映射中")
    @GetMapping("/params")
    public ResultWrapper<Map<String, String>> listPublicParams() {
        return ResultWrapper.success(paramCacheService.batchGetValues(SystemParamKeys.PUBLIC_KEYS));
    }
}
