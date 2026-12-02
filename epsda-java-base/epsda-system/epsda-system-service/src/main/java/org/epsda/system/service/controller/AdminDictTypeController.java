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
import org.epsda.system.api.dto.DictStatusUpdateRequest;
import org.epsda.system.api.dto.DictTypeCreateRequest;
import org.epsda.system.api.dto.DictTypePageQueryRequest;
import org.epsda.system.api.dto.DictTypeUpdateRequest;
import org.epsda.system.api.vo.DictTypeVO;
import org.epsda.system.service.service.DictTypeService;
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
 * Description: 管理端字典类型维护接口
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:35
 * Package Name: org.epsda.system.service.controller
 * Project Name: epsda-java-base
 */
@Tag(name = "字典类型管理", description = "管理端字典类型分页查询、新增、编辑、启停与虚拟删除")
@RestController
@RequestMapping(SystemApiPaths.ADMIN_DICT_TYPES_BASE)
@RequiredArgsConstructor
public class AdminDictTypeController {

    private static final String OPER_LOG_MODULE = "字典类型管理";

    private final DictTypeService dictTypeService;

    @Operation(summary = "分页查询字典类型列表")
    @SaAdminCheckPermission(SystemPermissionCodes.DICT_TYPE_LIST)
    @GetMapping("/page")
    public ResultWrapper<PageResult<DictTypeVO>> page(@Valid DictTypePageQueryRequest query) {
        return ResultWrapper.success(dictTypeService.pageDictTypes(query));
    }

    @Operation(summary = "查询字典类型详情")
    @SaAdminCheckPermission(SystemPermissionCodes.DICT_TYPE_LIST)
    @GetMapping("/{id}")
    public ResultWrapper<DictTypeVO> detail(@PathVariable Long id) {
        return ResultWrapper.success(dictTypeService.getDictType(id));
    }

    @Operation(summary = "新增字典类型")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.CREATE)
    @SaAdminCheckPermission(SystemPermissionCodes.DICT_TYPE_CREATE)
    @PostMapping("/create")
    public ResultWrapper<String> create(@Valid @RequestBody DictTypeCreateRequest request) {
        return ResultWrapper.success(String.valueOf(dictTypeService.createDictType(request)));
    }

    @Operation(summary = "编辑字典类型")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.UPDATE)
    @SaAdminCheckPermission(SystemPermissionCodes.DICT_TYPE_UPDATE)
    @PutMapping("/{id}")
    public ResultWrapper<Void> update(@PathVariable Long id, @Valid @RequestBody DictTypeUpdateRequest request) {
        dictTypeService.updateDictType(id, request);
        return ResultWrapper.success();
    }

    @Operation(summary = "启用或禁用字典类型")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.STATUS)
    @SaAdminCheckPermission(SystemPermissionCodes.DICT_TYPE_STATUS)
    @PutMapping("/{id}/status")
    public ResultWrapper<Void> updateStatus(@PathVariable Long id,
                                            @Valid @RequestBody DictStatusUpdateRequest request) {
        dictTypeService.updateDictTypeStatus(id, request);
        return ResultWrapper.success();
    }

    @Operation(summary = "虚拟删除字典类型")
    @Idempotent(key = "#id")
    @OperLog(module = OPER_LOG_MODULE, type = OperType.DELETE)
    @SaAdminCheckPermission(SystemPermissionCodes.DICT_TYPE_DELETE)
    @DeleteMapping("/{id}")
    public ResultWrapper<Void> delete(@PathVariable Long id) {
        dictTypeService.deleteDictType(id);
        return ResultWrapper.success();
    }
}
