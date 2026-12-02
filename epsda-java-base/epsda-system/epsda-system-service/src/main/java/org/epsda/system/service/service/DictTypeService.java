package org.epsda.system.service.service;

import org.epsda.common.domain.response.PageResult;
import org.epsda.system.api.dto.DictStatusUpdateRequest;
import org.epsda.system.api.dto.DictTypeCreateRequest;
import org.epsda.system.api.dto.DictTypePageQueryRequest;
import org.epsda.system.api.dto.DictTypeUpdateRequest;
import org.epsda.system.api.vo.DictTypeVO;

/**
 * Created with IntelliJ IDEA.
 * Description: 字典类型管理服务接口
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:32
 * Package Name: org.epsda.system.service.service
 * Project Name: epsda-java-base
 */
public interface DictTypeService {

    /**
     * 分页查询字典类型列表
     *
     * @param query 分页与过滤条件
     * @return 字典类型分页结果
     */
    PageResult<DictTypeVO> pageDictTypes(DictTypePageQueryRequest query);

    /**
     * 根据主键查询字典类型详情
     *
     * @param id 字典类型 ID
     * @return 字典类型详情
     */
    DictTypeVO getDictType(Long id);

    /**
     * 新增字典类型
     *
     * @param request 新增请求
     * @return 新建字典类型 ID
     */
    Long createDictType(DictTypeCreateRequest request);

    /**
     * 编辑字典类型（不含编码修改）
     *
     * @param id      字典类型 ID
     * @param request 编辑请求
     */
    void updateDictType(Long id, DictTypeUpdateRequest request);

    /**
     * 启用或禁用字典类型
     *
     * @param id      字典类型 ID
     * @param request 状态更新请求
     */
    void updateDictTypeStatus(Long id, DictStatusUpdateRequest request);

    /**
     * 虚拟删除字典类型（存在未删除字典项或为内置字典时拒绝删除）
     *
     * @param id 字典类型 ID
     */
    void deleteDictType(Long id);
}
