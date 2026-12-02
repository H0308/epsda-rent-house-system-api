package org.epsda.system.service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.epsda.common.domain.response.PageResult;
import org.epsda.common.domain.response.ResultWrapper;
import org.epsda.common.idempotent.annotation.Idempotent;
import org.epsda.common.operlog.annotation.OperLog;
import org.epsda.common.operlog.enums.OperType;
import org.epsda.common.security.annotation.SaAdminCheckPermission;
import org.epsda.system.api.constants.SystemApiPaths;
import org.epsda.system.api.constants.SystemPermissionCodes;
import org.epsda.system.api.dto.OperLogBatchDeleteRequest;
import org.epsda.system.api.dto.OperLogCleanRequest;
import org.epsda.system.api.dto.OperLogPageQueryRequest;
import org.epsda.system.api.vo.OperLogDetailVO;
import org.epsda.system.api.vo.OperLogPageVO;
import org.epsda.system.service.service.OperLogService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

/**
 * Created with IntelliJ IDEA.
 * Description: 管理端操作日志分页查询、详情查看、虚拟删除与按天清理接口
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:22
 * Package Name: org.epsda.system.service.controller
 * Project Name: epsda-java-base
 */
@Tag(name = "操作日志管理", description = "全站微服务操作日志检索、详情排查、虚拟删除与按保留天数清理")
@RestController
@RequestMapping(SystemApiPaths.ADMIN_OPER_LOGS_BASE)
@RequiredArgsConstructor
public class AdminOperLogController {

    private static final String OPER_LOG_MODULE = "操作日志管理";

    private final OperLogService operLogService;

    @Operation(summary = "分页查询操作日志列表")
    @SaAdminCheckPermission(SystemPermissionCodes.OPER_LOG_LIST)
    @GetMapping("/page")
    public ResultWrapper<PageResult<OperLogPageVO>> page(@Valid OperLogPageQueryRequest query) {
        return ResultWrapper.success(operLogService.pageOperLogs(query));
    }

    @Operation(summary = "查询操作日志完整详情")
    @SaAdminCheckPermission(SystemPermissionCodes.OPER_LOG_LIST)
    @GetMapping("/{id}")
    public ResultWrapper<OperLogDetailVO> detail(@PathVariable Long id) {
        return ResultWrapper.success(operLogService.getOperLogDetail(id));
    }

    @Operation(summary = "虚拟删除单条操作日志")
    @Idempotent(key = "#id")
    @OperLog(module = OPER_LOG_MODULE, type = OperType.DELETE)
    @SaAdminCheckPermission(SystemPermissionCodes.OPER_LOG_DELETE)
    @DeleteMapping("/{id}")
    public ResultWrapper<Void> delete(@PathVariable Long id) {
        operLogService.deleteOperLog(id);
        return ResultWrapper.success();
    }

    @Operation(summary = "批量虚拟删除操作日志")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.DELETE)
    @SaAdminCheckPermission(SystemPermissionCodes.OPER_LOG_DELETE)
    @PostMapping("/batch-delete")
    public ResultWrapper<Integer> batchDelete(@Valid @RequestBody OperLogBatchDeleteRequest request) {
        return ResultWrapper.success(operLogService.batchDeleteOperLogs(request));
    }

    @Operation(summary = "按保留天数虚拟清理历史操作日志")
    @Idempotent(interval = 5, timeUnit = TimeUnit.SECONDS, includeOperator = false, delOnSuccess = true)
    @OperLog(module = OPER_LOG_MODULE, type = OperType.CLEAN)
    @SaAdminCheckPermission(SystemPermissionCodes.OPER_LOG_CLEAN)
    @PostMapping("/clean")
    public ResultWrapper<Integer> clean(@Valid @RequestBody OperLogCleanRequest request) {
        return ResultWrapper.success(operLogService.cleanOperLogsBeforeDays(request));
    }
}
