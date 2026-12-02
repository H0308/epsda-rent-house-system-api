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
import org.epsda.system.api.dto.DictItemCreateRequest;
import org.epsda.system.api.dto.DictItemPageQueryRequest;
import org.epsda.system.api.dto.DictItemUpdateRequest;
import org.epsda.system.api.dto.DictStatusUpdateRequest;
import org.epsda.system.api.vo.DictItemVO;
import org.epsda.system.service.service.DictItemService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 管理端字典项维护接口
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:35
 * Package Name: org.epsda.system.service.controller
 * Project Name: epsda-java-base
 */
@Tag(name = "字典项管理", description = "管理端字典项查询、新增、编辑、启停与虚拟删除")
@RestController
@RequestMapping(SystemApiPaths.ADMIN_DICT_ITEMS_BASE)
@RequiredArgsConstructor
public class AdminDictItemController {

    private static final String OPER_LOG_MODULE = "字典项管理";

    private final DictItemService dictItemService;

    @Operation(summary = "分页查询指定字典类型下的字典项")
    @SaAdminCheckPermission(SystemPermissionCodes.DICT_ITEM_LIST)
    @GetMapping("/page")
    public ResultWrapper<PageResult<DictItemVO>> page(@Valid DictItemPageQueryRequest query) {
        return ResultWrapper.success(dictItemService.pageDictItems(query));
    }

    @Operation(summary = "按字典类型 ID 查询全部字典项（含禁用项）")
    @SaAdminCheckPermission(SystemPermissionCodes.DICT_ITEM_LIST)
    @GetMapping("/list")
    public ResultWrapper<List<DictItemVO>> listByType(@RequestParam Long dictTypeId) {
        return ResultWrapper.success(dictItemService.listDictItemsByTypeId(dictTypeId));
    }

    @Operation(summary = "新增字典项")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.CREATE)
    @SaAdminCheckPermission(SystemPermissionCodes.DICT_ITEM_CREATE)
    @PostMapping("/create")
    public ResultWrapper<String> create(@Valid @RequestBody DictItemCreateRequest request) {
        return ResultWrapper.success(String.valueOf(dictItemService.createDictItem(request)));
    }

    @Operation(summary = "编辑字典项")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.UPDATE)
    @SaAdminCheckPermission(SystemPermissionCodes.DICT_ITEM_UPDATE)
    @PutMapping("/{id}")
    public ResultWrapper<Void> update(@PathVariable Long id, @Valid @RequestBody DictItemUpdateRequest request) {
        dictItemService.updateDictItem(id, request);
        return ResultWrapper.success();
    }

    @Operation(summary = "启用或禁用字典项")
    @Idempotent
    @OperLog(module = OPER_LOG_MODULE, type = OperType.STATUS)
    @SaAdminCheckPermission(SystemPermissionCodes.DICT_ITEM_STATUS)
    @PutMapping("/{id}/status")
    public ResultWrapper<Void> updateStatus(@PathVariable Long id,
                                            @Valid @RequestBody DictStatusUpdateRequest request) {
        dictItemService.updateDictItemStatus(id, request);
        return ResultWrapper.success();
    }

    @Operation(summary = "虚拟删除字典项")
    @Idempotent(key = "#id")
    @OperLog(module = OPER_LOG_MODULE, type = OperType.DELETE)
    @SaAdminCheckPermission(SystemPermissionCodes.DICT_ITEM_DELETE)
    @DeleteMapping("/{id}")
    public ResultWrapper<Void> delete(@PathVariable Long id) {
        dictItemService.deleteDictItem(id);
        return ResultWrapper.success();
    }
}
