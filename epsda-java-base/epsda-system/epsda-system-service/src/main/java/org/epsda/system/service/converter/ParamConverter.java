package org.epsda.system.service.converter;

import org.epsda.common.core.config.MapStructConfig;
import org.epsda.system.api.constants.SystemServiceConstants;
import org.epsda.system.api.vo.ParamVO;
import org.epsda.system.service.entity.SysParam;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统参数模块实体与视图对象 MapStruct 转换器
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 10:00
 * Package Name: org.epsda.system.service.converter
 * Project Name: epsda-java-base
 */
@Mapper(config = MapStructConfig.class)
public interface ParamConverter {

    @Mapping(target = "builtin", source = "builtin", qualifiedByName = "paramFlagToBoolean")
    ParamVO toParamVO(SysParam entity);

    @Named("paramFlagToBoolean")
    default Boolean paramFlagToBoolean(Integer flag) {
        return flag != null && flag == SystemServiceConstants.FLAG_YES;
    }
}
