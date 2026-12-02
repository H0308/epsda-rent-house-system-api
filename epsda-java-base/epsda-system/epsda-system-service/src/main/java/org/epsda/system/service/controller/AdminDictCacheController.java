package org.epsda.system.service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.epsda.common.domain.response.ResultWrapper;
import org.epsda.common.idempotent.annotation.Idempotent;
import org.epsda.common.operlog.annotation.OperLog;
import org.epsda.common.operlog.enums.OperType;
import org.epsda.common.security.annotation.SaAdminCheckPermission;
import org.epsda.system.api.constants.SystemApiPaths;
import org.epsda.system.api.constants.SystemPermissionCodes;
import org.epsda.system.service.service.DictCacheService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

/**
 * Created with IntelliJ IDEA.
 * Description: 管理端字典缓存运维接口
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:35
 * Package Name: org.epsda.system.service.controller
 * Project Name: epsda-java-base
 */
@Tag(name = "字典缓存管理", description = "手动清理或预热系统字典两级缓存")
@RestController
@RequestMapping(SystemApiPaths.ADMIN_DICT_CACHE_BASE)
@RequiredArgsConstructor
public class AdminDictCacheController {

    private static final String OPER_LOG_MODULE = "字典缓存管理";

    private final DictCacheService dictCacheService;

    @Operation(summary = "全量清理字典两级缓存")
    @Idempotent(key = "'all'", interval = 10, timeUnit = TimeUnit.SECONDS, includeOperator = false, delOnSuccess = true)
    @OperLog(module = OPER_LOG_MODULE, type = OperType.CACHE)
    @SaAdminCheckPermission(SystemPermissionCodes.DICT_CACHE_REFRESH)
    @PostMapping("/refresh")
    public ResultWrapper<Void> refreshAll() {
        dictCacheService.refreshAll();
        return ResultWrapper.success();
    }

    @Operation(summary = "按字典编码刷新单个字典两级缓存")
    @Idempotent(key = "#dictCode", interval = 10, timeUnit = TimeUnit.SECONDS, includeOperator = false, delOnSuccess = true)
    @OperLog(module = OPER_LOG_MODULE, type = OperType.CACHE)
    @SaAdminCheckPermission(SystemPermissionCodes.DICT_CACHE_REFRESH)
    @PostMapping("/refresh/{dictCode}")
    public ResultWrapper<Void> refreshByCode(@PathVariable String dictCode) {
        dictCacheService.refreshByCode(dictCode);
        return ResultWrapper.success();
    }
}
