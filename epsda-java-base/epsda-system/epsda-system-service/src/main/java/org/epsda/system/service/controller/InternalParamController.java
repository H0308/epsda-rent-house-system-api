package org.epsda.system.service.controller;

import lombok.RequiredArgsConstructor;
import org.epsda.common.domain.response.ResultWrapper;
import org.epsda.system.api.constants.SystemApiPaths;
import org.epsda.system.api.feign.ParamInternalFeignClient;
import org.epsda.system.service.service.ParamCacheService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Created with IntelliJ IDEA.
 * Description: 微服务间内部只读系统参数接口实现（按 OpenFeign 抽取模式实现 ParamInternalFeignClient，网关不对外暴露）
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 10:00
 * Package Name: org.epsda.system.service.controller
 * Project Name: epsda-java-base
 */
@RestController
@RequestMapping(SystemApiPaths.INTERNAL_PARAM_BASE)
@RequiredArgsConstructor
public class InternalParamController implements ParamInternalFeignClient {

    private final ParamCacheService paramCacheService;

    @Override
    @GetMapping("/value")
    public ResultWrapper<String> getValue(@RequestParam("paramKey") String paramKey) {
        return ResultWrapper.success(paramCacheService.getValue(paramKey));
    }

    @Override
    @GetMapping("/values/batch")
    public ResultWrapper<Map<String, String>> batchGetValues(@RequestParam("keys") List<String> keys) {
        return ResultWrapper.success(paramCacheService.batchGetValues(keys));
    }
}
