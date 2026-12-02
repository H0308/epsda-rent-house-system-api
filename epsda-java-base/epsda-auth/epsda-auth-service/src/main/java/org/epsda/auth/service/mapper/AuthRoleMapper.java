package org.epsda.auth.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.epsda.auth.service.entity.AuthRole;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 角色表 Mapper
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:05
 * Package Name: org.epsda.auth.service.mapper
 * Project Name: epsda-java-base
 */
public interface AuthRoleMapper extends BaseMapper<AuthRole> {

    /**
     * 查询指定账号下已启用的有效角色列表
     *
     * @param accountType   账号体系类型
     * @param accountId     账号 ID
     * @param enabledStatus 启用状态值
     * @param notDeleted    未删除标识值
     * @return 有效角色列表
     */
    List<AuthRole> selectEnabledRolesByAccount(
            @Param("accountType") String accountType,
            @Param("accountId") Long accountId,
            @Param("enabledStatus") Integer enabledStatus,
            @Param("notDeleted") Long notDeleted
    );
}
