package org.epsda.system.service.service;

import org.epsda.common.domain.response.PageResult;
import org.epsda.system.api.dto.ParamCreateRequest;
import org.epsda.system.api.dto.ParamPageQueryRequest;
import org.epsda.system.api.dto.ParamUpdateRequest;
import org.epsda.system.api.vo.ParamVO;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统参数管理服务接口
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 10:00
 * Package Name: org.epsda.system.service.service
 * Project Name: epsda-java-base
 */
public interface ParamService {

    /**
     * 分页查询系统参数列表
     *
     * @param query 分页与过滤条件
     * @return 系统参数分页结果
     */
    PageResult<ParamVO> pageParams(ParamPageQueryRequest query);

    /**
     * 根据主键查询系统参数详情
     *
     * @param id 系统参数 ID
     * @return 系统参数详情
     */
    ParamVO getParam(Long id);

    /**
     * 新增系统参数
     *
     * @param request 新增请求
     * @return 新建系统参数 ID
     */
    Long createParam(ParamCreateRequest request);

    /**
     * 编辑系统参数（参数键与值类型不可修改）
     *
     * @param id      系统参数 ID
     * @param request 编辑请求
     */
    void updateParam(Long id, ParamUpdateRequest request);

    /**
     * 虚拟删除系统参数（内置参数拒绝删除）
     *
     * @param id 系统参数 ID
     */
    void deleteParam(Long id);
}
