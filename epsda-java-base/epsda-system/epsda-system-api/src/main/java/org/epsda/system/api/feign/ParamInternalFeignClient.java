package org.epsda.system.api.feign;

import org.epsda.common.domain.response.ResultWrapper;
import org.epsda.system.api.constants.SystemApiPaths;
import org.epsda.system.api.constants.SystemServiceConstants;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * Created with IntelliJ IDEA.
 * Description: 供其他业务微服务声明式调用的系统参数内部只读 OpenFeign 客户端
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 10:00
 * Package Name: org.epsda.system.api.feign
 * Project Name: epsda-java-base
 */
@FeignClient(
        name = SystemServiceConstants.SERVICE_NAME,
        contextId = "paramInternalFeignClient",
        path = SystemApiPaths.INTERNAL_PARAM_BASE
)
public interface ParamInternalFeignClient {

    /**
     * 按参数键查询参数值
     *
     * @param paramKey 参数键
     * @return 参数值（参数不存在时返回 null）
     */
    @GetMapping("/value")
    ResultWrapper<String> getValue(@RequestParam("paramKey") String paramKey);

    /**
     * 批量按参数键查询参数值映射
     *
     * @param keys 参数键列表
     * @return 按入参顺序排列的参数键与参数值映射（不存在的参数键不出现在映射中）
     */
    @GetMapping("/values/batch")
    ResultWrapper<Map<String, String>> batchGetValues(@RequestParam("keys") List<String> keys);
}
