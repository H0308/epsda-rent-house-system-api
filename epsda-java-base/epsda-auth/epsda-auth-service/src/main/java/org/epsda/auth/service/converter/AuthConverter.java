package org.epsda.auth.service.converter;

import org.epsda.auth.api.vo.AdminAccountVO;
import org.epsda.auth.api.vo.AdminProfileVO;
import org.epsda.auth.api.vo.PermissionTreeVO;
import org.epsda.auth.api.vo.RoleVO;
import org.epsda.auth.api.vo.UserAccountVO;
import org.epsda.auth.api.vo.UserProfileVO;
import org.epsda.auth.service.entity.AuthAdmin;
import org.epsda.auth.service.entity.AuthPermission;
import org.epsda.auth.service.entity.AuthRole;
import org.epsda.auth.service.entity.AuthUser;
import org.epsda.common.core.config.MapStructConfig;
import org.mapstruct.Mapper;

/**
 * Created with IntelliJ IDEA.
 * Description: 鉴权模块实体与视图对象 MapStruct 转换器
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:05
 * Package Name: org.epsda.auth.service.converter
 * Project Name: epsda-java-base
 */
@Mapper(config = MapStructConfig.class)
public interface AuthConverter {

    AdminProfileVO toAdminProfileVO(AuthAdmin admin);

    AdminAccountVO toAdminAccountVO(AuthAdmin admin);

    UserProfileVO toUserProfileVO(AuthUser user);

    UserAccountVO toUserAccountVO(AuthUser user);

    RoleVO toRoleVO(AuthRole role);

    PermissionTreeVO toPermissionTreeVO(AuthPermission permission);
}
