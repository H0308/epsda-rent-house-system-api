package org.epsda.auth.service.service;

import org.epsda.auth.api.dto.AdminCreateRequest;
import org.epsda.auth.api.dto.AdminUpdateRequest;
import org.epsda.auth.api.dto.AssignRolesRequest;
import org.epsda.auth.api.dto.PageQueryRequest;
import org.epsda.auth.api.dto.StatusUpdateRequest;
import org.epsda.auth.api.vo.AdminAccountVO;
import org.epsda.common.domain.response.PageResult;

/**
 * Created with IntelliJ IDEA.
 * Description: 后台管理员账号管理服务接口
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:40
 * Package Name: org.epsda.auth.service.service
 * Project Name: epsda-java-base
 */
public interface AdminManageService {

    /**
     * 分页查询管理员账号列表
     *
     * @param query 分页与过滤条件
     * @return 分页结果
     */
    PageResult<AdminAccountVO> pageAdmins(PageQueryRequest query);

    /**
     * 创建管理员账号
     *
     * @param request 创建参数
     * @return 新建管理员 ID
     */
    Long createAdmin(AdminCreateRequest request);

    /**
     * 更新管理员资料
     *
     * @param adminId 管理员 ID
     * @param request 更新参数
     */
    void updateAdmin(Long adminId, AdminUpdateRequest request);

    /**
     * 将指定管理员头像重置为系统默认头像
     *
     * @param adminId 管理员 ID
     * @return 重置后的默认头像地址
     */
    String resetAdminAvatar(Long adminId);

    /**
     * 为指定管理员重置随机密码并发送至其绑定邮箱（重置后强制下线）
     *
     * @param adminId 管理员 ID
     */
    void resetAdminPassword(Long adminId);

    /**
     * 启用或禁用管理员账号（禁用时自动踢人下线）
     *
     * @param adminId 管理员 ID
     * @param request 状态更新参数
     */
    void updateAdminStatus(Long adminId, StatusUpdateRequest request);

    /**
     * 虚拟删除管理员账号
     *
     * @param adminId 管理员 ID
     */
    void deleteAdmin(Long adminId);

    /**
     * 为管理员分配角色
     *
     * @param adminId 管理员 ID
     * @param request 角色分配参数
     */
    void assignRoles(Long adminId, AssignRolesRequest request);
}
