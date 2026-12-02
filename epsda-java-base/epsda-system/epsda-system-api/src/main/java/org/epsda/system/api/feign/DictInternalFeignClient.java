package org.epsda.system.api.feign;

import org.epsda.common.domain.response.ResultWrapper;
import org.epsda.system.api.constants.SystemApiPaths;
import org.epsda.system.api.constants.SystemServiceConstants;
import org.epsda.system.api.vo.DictOptionVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * Created with IntelliJ IDEA.
 * Description: 供其他业务微服务声明式调用的系统字典内部只读 OpenFeign 客户端
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:25
 * Package Name: org.epsda.system.api.feign
 * Project Name: epsda-java-base
 */
@FeignClient(
        name = SystemServiceConstants.SERVICE_NAME,
        contextId = "dictInternalFeignClient",
        path = SystemApiPaths.INTERNAL_DICT_BASE
)
public interface DictInternalFeignClient {

    /**
     * 按字典编码查询启用状态的字典选项列表
     *
     * @param dictCode 字典唯一编码
     * @return 启用选项列表（类型不存在或已禁用时返回空列表）
     */
    @GetMapping("/options/{dictCode}")
    ResultWrapper<List<DictOptionVO>> listEnabledOptions(@PathVariable("dictCode") String dictCode);

    /**
     * 批量按字典编码查询启用状态的字典选项映射
     *
     * @param codes 字典编码列表
     * @return 按字典编码分组的启用选项映射
     */
    @GetMapping("/options/batch")
    ResultWrapper<Map<String, List<DictOptionVO>>> batchListEnabledOptions(@RequestParam("codes") List<String> codes);

    /**
     * 根据字典编码与字典值翻译展示标签文案
     *
     * @param dictCode  字典唯一编码
     * @param itemValue 字典值
     * @return 匹配的展示标签（未命中或已禁用时返回 null）
     */
    @GetMapping("/label")
    ResultWrapper<String> getItemLabel(@RequestParam("dictCode") String dictCode,
                                        @RequestParam("itemValue") String itemValue);

    /**
     * 校验指定字典值是否为对应字典类型下的有效启用值
     *
     * @param dictCode  字典唯一编码
     * @param itemValue 字典值
     * @return true 表示有效启用，false 表示不存在或已禁用
     */
    @GetMapping("/valid")
    ResultWrapper<Boolean> isValidItemValue(@RequestParam("dictCode") String dictCode,
                                            @RequestParam("itemValue") String itemValue);
}
