package org.epsda.auth.service.service;

import org.epsda.auth.api.vo.PermissionTreeVO;
import org.epsda.auth.service.entity.AuthPermission;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 账号角色与权限缓存加载、失效及菜单树构建服务接口
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:40
 * Package Name: org.epsda.auth.service.service
 * Project Name: epsda-java-base
 */
public interface AuthPermissionCacheService {

    /**
     * 查询数据库并刷新指定账号在 Redis 中的角色与权限集合缓存
     *
     * @param accountType 账号体系编码
     * @param accountId   账号 ID
     * @return 最新角色与权限快照
     */
    AccountAuthSnapshot refreshAccountAuthCache(String accountType, Long accountId);

    /**
     * 清理单个账号的角色与权限缓存
     *
     * @param accountType 账号体系编码
     * @param accountId   账号 ID
     */
    void evictAccountAuthCache(String accountType, Long accountId);

    /**
     * 清理指定角色关联的所有账号缓存
     *
     * @param roleId 角色 ID
     */
    void evictByRoleId(Long roleId);

    /**
     * 清理指定权限关联的所有角色对应的账号缓存
     *
     * @param permissionId 权限 ID
     */
    void evictByPermissionId(Long permissionId);

    /**
     * 构建指定管理员可访问的目录与菜单树（排除按钮级权限）
     *
     * @param accountType 账号体系编码
     * @param accountId   账号 ID
     * @return 菜单树列表
     */
    List<PermissionTreeVO> buildMenuTree(String accountType, Long accountId);

    /**
     * 将扁平权限集合组装为父子树形结构
     *
     * @param permissions 扁平权限集合
     * @return 权限树根节点列表
     */
    List<PermissionTreeVO> buildPermissionTree(List<AuthPermission> permissions);

    /**
     * 账号有效角色与权限快照
     *
     * @param roles       角色编码列表
     * @param permissions 权限标识列表
     */
    record AccountAuthSnapshot(List<String> roles, List<String> permissions) {
    }
}
