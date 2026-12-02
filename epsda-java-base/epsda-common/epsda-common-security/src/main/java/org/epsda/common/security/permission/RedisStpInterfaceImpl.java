package org.epsda.common.security.permission;

import cn.dev33.satoken.stp.StpInterface;
import com.fasterxml.jackson.core.type.TypeReference;
import org.epsda.common.redis.service.RedisService;
import org.epsda.common.security.constants.SecurityConstants;

import java.util.Collections;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 基于共享 Redis 缓存的 Sa-Token 权限与角色统一加载实现
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:50
 * Package Name: org.epsda.common.security.permission
 * Project Name: epsda-java-base
 */
public class RedisStpInterfaceImpl implements StpInterface {

    private static final TypeReference<List<String>> STRING_LIST_TYPE = new TypeReference<>() {
    };

    private final RedisService redisService;
    private final PermissionFallbackLoader fallbackLoader;

    public RedisStpInterfaceImpl(RedisService redisService, PermissionFallbackLoader fallbackLoader) {
        this.redisService = redisService;
        this.fallbackLoader = fallbackLoader;
    }

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        if (loginId == null || loginType == null) {
            return Collections.emptyList();
        }
        String cacheKey = SecurityConstants.buildPermCacheKey(loginType, loginId);
        List<String> cached = redisService.getCacheObject(cacheKey, STRING_LIST_TYPE);
        if (cached != null) {
            return cached;
        }
        if (fallbackLoader != null) {
            List<String> loaded = fallbackLoader.loadPermissions(loginType, Long.valueOf(loginId.toString()));
            return loaded == null ? Collections.emptyList() : loaded;
        }
        return Collections.emptyList();
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        if (loginId == null || loginType == null) {
            return Collections.emptyList();
        }
        String cacheKey = SecurityConstants.buildRoleCacheKey(loginType, loginId);
        List<String> cached = redisService.getCacheObject(cacheKey, STRING_LIST_TYPE);
        if (cached != null) {
            return cached;
        }
        if (fallbackLoader != null) {
            List<String> loaded = fallbackLoader.loadRoles(loginType, Long.valueOf(loginId.toString()));
            return loaded == null ? Collections.emptyList() : loaded;
        }
        return Collections.emptyList();
    }
}
