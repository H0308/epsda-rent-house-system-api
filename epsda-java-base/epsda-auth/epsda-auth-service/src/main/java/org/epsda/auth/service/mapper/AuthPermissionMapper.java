package org.epsda.auth.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.epsda.auth.service.entity.AuthPermission;

import java.util.Collection;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 权限与菜单资源表 Mapper
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:05
 * Package Name: org.epsda.auth.service.mapper
 * Project Name: epsda-java-base
 */
public interface AuthPermissionMapper extends BaseMapper<AuthPermission> {

    /**
     * 根据角色 ID 集合查询已启用的去重权限资源列表
     *
     * @param roleIds       角色 ID 集合
     * @param accountType   账号体系类型
     * @param enabledStatus 启用状态值
     * @param notDeleted    未删除标识值
     * @return 有效权限资源列表
     */
    List<AuthPermission> selectEnabledPermissionsByRoleIds(
            @Param("roleIds") Collection<Long> roleIds,
            @Param("accountType") String accountType,
            @Param("enabledStatus") Integer enabledStatus,
            @Param("notDeleted") Long notDeleted
    );
}
