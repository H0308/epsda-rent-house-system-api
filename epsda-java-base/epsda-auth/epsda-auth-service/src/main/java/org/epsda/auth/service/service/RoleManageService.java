package org.epsda.auth.service.service;

import org.epsda.auth.api.dto.AssignPermissionsRequest;
import org.epsda.auth.api.dto.RoleSaveRequest;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.vo.RoleVO;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: RBAC 角色管理与授权服务接口
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:40
 * Package Name: org.epsda.auth.service.service
 * Project Name: epsda-java-base
 */
public interface RoleManageService {

    /**
     * 查询角色列表
     *
     * @param accountType 可选账号体系过滤
     * @return 角色列表
     */
    List<RoleVO> listRoles(AccountType accountType);

    /**
     * 新增角色
     *
     * @param request 角色参数
     * @return 新建角色 ID
     */
    Long createRole(RoleSaveRequest request);

    /**
     * 编辑角色
     *
     * @param roleId  角色 ID
     * @param request 角色参数
     */
    void updateRole(Long roleId, RoleSaveRequest request);

    /**
     * 虚拟删除角色
     *
     * @param roleId 角色 ID
     */
    void deleteRole(Long roleId);

    /**
     * 为角色分配权限资源
     *
     * @param roleId  角色 ID
     * @param request 权限分配参数
     */
    void assignPermissions(Long roleId, AssignPermissionsRequest request);
}
