package org.epsda.common.security.permission;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 权限与角色缓存未命中时的回源加载扩展接口
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:50
 * Package Name: org.epsda.common.security.permission
 * Project Name: epsda-java-base
 */
public interface PermissionFallbackLoader {

    /**
     * 回源加载指定账号的权限标识集合（实现方应同步回填 Redis 缓存）
     *
     * @param loginType 账号体系类型
     * @param accountId 账号 ID
     * @return 权限标识集合
     */
    List<String> loadPermissions(String loginType, Long accountId);

    /**
     * 回源加载指定账号的角色编码集合（实现方应同步回填 Redis 缓存）
     *
     * @param loginType 账号体系类型
     * @param accountId 账号 ID
     * @return 角色编码集合
     */
    List<String> loadRoles(String loginType, Long accountId);
}
