package org.epsda.auth.service.service;

import org.epsda.auth.api.dto.AssignRolesRequest;
import org.epsda.auth.api.dto.PageQueryRequest;
import org.epsda.auth.api.dto.StatusUpdateRequest;
import org.epsda.auth.api.vo.UserAccountVO;
import org.epsda.common.domain.response.PageResult;

/**
 * Created with IntelliJ IDEA.
 * Description: 后台普通用户管理服务接口
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:40
 * Package Name: org.epsda.auth.service.service
 * Project Name: epsda-java-base
 */
public interface UserManageService {

    /**
     * 分页查询普通用户列表
     *
     * @param query 分页与过滤条件
     * @return 分页结果
     */
    PageResult<UserAccountVO> pageUsers(PageQueryRequest query);

    /**
     * 启用或禁用普通用户（禁用时自动踢人下线）
     *
     * @param userId  用户 ID
     * @param request 状态更新参数
     */
    void updateUserStatus(Long userId, StatusUpdateRequest request);

    /**
     * 虚拟删除普通用户账号
     *
     * @param userId 用户 ID
     */
    void deleteUser(Long userId);

    /**
     * 为普通用户分配角色
     *
     * @param userId  用户 ID
     * @param request 角色分配参数
     */
    void assignRoles(Long userId, AssignRolesRequest request);

    /**
     * 将指定普通用户头像重置为系统默认头像
     *
     * @param userId 用户 ID
     * @return 重置后的默认头像地址
     */
    String resetUserAvatar(Long userId);

    /**
     * 为指定普通用户重置随机密码并发送至其绑定邮箱（重置后强制下线）
     *
     * @param userId 用户 ID
     */
    void resetUserPassword(Long userId);
}
