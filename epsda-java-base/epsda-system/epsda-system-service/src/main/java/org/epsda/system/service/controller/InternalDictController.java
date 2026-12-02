package org.epsda.system.service.controller;

import lombok.RequiredArgsConstructor;
import org.epsda.common.domain.response.ResultWrapper;
import org.epsda.system.api.constants.SystemApiPaths;
import org.epsda.system.api.feign.DictInternalFeignClient;
import org.epsda.system.api.vo.DictOptionVO;
import org.epsda.system.service.service.DictQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Created with IntelliJ IDEA.
 * Description: 微服务间内部只读字典接口实现（按 OpenFeign 抽取模式实现 DictInternalFeignClient，网关不对外暴露）
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:35
 * Package Name: org.epsda.system.service.controller
 * Project Name: epsda-java-base
 */
@RestController
@RequestMapping(SystemApiPaths.INTERNAL_DICT_BASE)
@RequiredArgsConstructor
public class InternalDictController implements DictInternalFeignClient {

    private final DictQueryService dictQueryService;

    @Override
    @GetMapping("/options/{dictCode}")
    public ResultWrapper<List<DictOptionVO>> listEnabledOptions(@PathVariable("dictCode") String dictCode) {
        return ResultWrapper.success(dictQueryService.listEnabledOptions(dictCode));
    }

    @Override
    @GetMapping("/options/batch")
    public ResultWrapper<Map<String, List<DictOptionVO>>> batchListEnabledOptions(
            @RequestParam("codes") List<String> codes) {
        return ResultWrapper.success(dictQueryService.batchListEnabledOptions(codes));
    }

    @Override
    @GetMapping("/label")
    public ResultWrapper<String> getItemLabel(@RequestParam("dictCode") String dictCode,
                                                @RequestParam("itemValue") String itemValue) {
        return ResultWrapper.success(dictQueryService.getItemLabel(dictCode, itemValue));
    }

    @Override
    @GetMapping("/valid")
    public ResultWrapper<Boolean> isValidItemValue(@RequestParam("dictCode") String dictCode,
                                                    @RequestParam("itemValue") String itemValue) {
        return ResultWrapper.success(dictQueryService.isValidItemValue(dictCode, itemValue));
    }
}
