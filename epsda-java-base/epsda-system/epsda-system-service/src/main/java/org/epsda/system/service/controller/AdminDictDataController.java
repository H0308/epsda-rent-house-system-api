package org.epsda.system.service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.epsda.common.domain.response.ResultWrapper;
import org.epsda.common.security.annotation.SaAdminCheckLogin;
import org.epsda.system.api.constants.SystemApiPaths;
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
 * Description: 管理端业务只读字典消费接口（已登录管理员均可访问）
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:35
 * Package Name: org.epsda.system.service.controller
 * Project Name: epsda-java-base
 */
@Tag(name = "字典数据消费", description = "供管理端下拉框、表格回显等业务场景只读拉取启用状态字典项")
@RestController
@RequestMapping(SystemApiPaths.ADMIN_DICT_DATA_BASE)
@RequiredArgsConstructor
public class AdminDictDataController {

    private final DictQueryService dictQueryService;

    @Operation(summary = "按字典编码查询启用状态的字典选项列表")
    @SaAdminCheckLogin
    @GetMapping("/options/{dictCode}")
    public ResultWrapper<List<DictOptionVO>> listEnabledOptions(@PathVariable String dictCode) {
        return ResultWrapper.success(dictQueryService.listEnabledOptions(dictCode));
    }

    @Operation(summary = "批量按字典编码查询启用状态的字典选项映射")
    @SaAdminCheckLogin
    @GetMapping("/options/batch")
    public ResultWrapper<Map<String, List<DictOptionVO>>> batchListEnabledOptions(
            @RequestParam List<String> codes) {
        return ResultWrapper.success(dictQueryService.batchListEnabledOptions(codes));
    }
}
