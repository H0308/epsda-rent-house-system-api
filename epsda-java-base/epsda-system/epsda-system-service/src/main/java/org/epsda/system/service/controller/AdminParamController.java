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
import org.epsda.system.api.dto.ParamCreateRequest;
import org.epsda.system.api.dto.ParamPageQueryRequest;
import org.epsda.system.api.dto.ParamUpdateRequest;
import org.epsda.system.api.vo.ParamVO;
import org.epsda.system.service.service.ParamService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Created with IntelliJ IDEA.
 * Description: 管理端系统参数维护接口
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 10:00
 * Package Name: org.epsda.system.service.controller
 * Project Name: epsda-java-base
 */
@Tag(name = "系统参数管理", description = "管理端系统参数分页查询、新增、编辑与虚拟删除")
@RestController
@RequestMapping(SystemApiPaths.ADMIN_PARAMS_BASE)
@RequiredArgsConstructor
public class AdminParamController {

    private static final String OPER_LOG_MODULE = "系统参数管理";

    private final ParamService paramService;

    @Operation(summary = "分页查询系统参数列表")
    @SaAdminCheckPermission(SystemPermissionCodes.PARAM_LIST)
    @GetMapping("/page")
    public ResultWrapper<PageResult<ParamVO>> page(@Valid ParamPageQueryRequest query) {
        return ResultWrapper.success(paramService.pageParams(query));
    }

    @Operation(summary = "查询系统参数详情")
    @SaAdminCheckPermission(SystemPermissionCodes.PARAM_LIST)
    @GetMapping("/{id}")
    public ResultWrapper<ParamVO> detail(@PathVariable Long id) {
        return ResultWrapper.success(paramService.getParam(id));
    }

    @Operation(summary = "新增系统参数")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.CREATE)
    @SaAdminCheckPermission(SystemPermissionCodes.PARAM_CREATE)
    @PostMapping("/create")
    public ResultWrapper<String> create(@Valid @RequestBody ParamCreateRequest request) {
        return ResultWrapper.success(String.valueOf(paramService.createParam(request)));
    }

    @Operation(summary = "编辑系统参数")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.UPDATE)
    @SaAdminCheckPermission(SystemPermissionCodes.PARAM_UPDATE)
    @PutMapping("/{id}")
    public ResultWrapper<Void> update(@PathVariable Long id, @Valid @RequestBody ParamUpdateRequest request) {
        paramService.updateParam(id, request);
        return ResultWrapper.success();
    }

    @Operation(summary = "虚拟删除系统参数")
    @Idempotent(key = "#id")
    @OperLog(module = OPER_LOG_MODULE, type = OperType.DELETE)
    @SaAdminCheckPermission(SystemPermissionCodes.PARAM_DELETE)
    @DeleteMapping("/{id}")
    public ResultWrapper<Void> delete(@PathVariable Long id) {
        paramService.deleteParam(id);
        return ResultWrapper.success();
    }
}
