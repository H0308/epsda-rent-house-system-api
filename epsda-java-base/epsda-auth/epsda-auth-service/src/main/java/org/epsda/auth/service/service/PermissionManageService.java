package org.epsda.auth.service.service;

import org.epsda.auth.api.dto.PermissionSaveRequest;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.vo.PermissionTreeVO;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: RBAC 权限与菜单资源管理服务接口
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:40
 * Package Name: org.epsda.auth.service.service
 * Project Name: epsda-java-base
 */
public interface PermissionManageService {

    /**
     * 查询权限与菜单树
     *
     * @param accountType 可选账号体系过滤
     * @return 权限菜单树列表
     */
    List<PermissionTreeVO> listPermissionTree(AccountType accountType);

    /**
     * 新增权限或菜单节点
     *
     * @param request 权限保存参数
     * @return 新建权限 ID
     */
    Long createPermission(PermissionSaveRequest request);

    /**
     * 编辑权限或菜单节点
     *
     * @param permissionId 权限 ID
     * @param request      权限保存参数
     */
    void updatePermission(Long permissionId, PermissionSaveRequest request);

    /**
     * 虚拟删除权限或菜单节点
     *
     * @param permissionId 权限 ID
     */
    void deletePermission(Long permissionId);
}
