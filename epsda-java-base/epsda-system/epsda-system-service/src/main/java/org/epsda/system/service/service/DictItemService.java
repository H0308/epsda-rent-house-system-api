package org.epsda.system.service.service;

import org.epsda.common.domain.response.PageResult;
import org.epsda.system.api.dto.DictItemCreateRequest;
import org.epsda.system.api.dto.DictItemPageQueryRequest;
import org.epsda.system.api.dto.DictItemUpdateRequest;
import org.epsda.system.api.dto.DictStatusUpdateRequest;
import org.epsda.system.api.vo.DictItemVO;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 字典项管理服务接口
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:32
 * Package Name: org.epsda.system.service.service
 * Project Name: epsda-java-base
 */
public interface DictItemService {

    /**
     * 分页查询指定字典类型下的字典项（含禁用项）
     *
     * @param query 分页与过滤条件
     * @return 字典项分页结果
     */
    PageResult<DictItemVO> pageDictItems(DictItemPageQueryRequest query);

    /**
     * 按字典类型 ID 查询全部字典项管理视图（含禁用项）
     *
     * @param dictTypeId 所属字典类型 ID
     * @return 字典项列表
     */
    List<DictItemVO> listDictItemsByTypeId(Long dictTypeId);

    /**
     * 新增字典项
     *
     * @param request 新增请求
     * @return 新建字典项 ID
     */
    Long createDictItem(DictItemCreateRequest request);

    /**
     * 编辑字典项
     *
     * @param id      字典项 ID
     * @param request 编辑请求
     */
    void updateDictItem(Long id, DictItemUpdateRequest request);

    /**
     * 启用或禁用字典项
     *
     * @param id      字典项 ID
     * @param request 状态更新请求
     */
    void updateDictItemStatus(Long id, DictStatusUpdateRequest request);

    /**
     * 虚拟删除字典项
     *
     * @param id 字典项 ID
     */
    void deleteDictItem(Long id);
}
