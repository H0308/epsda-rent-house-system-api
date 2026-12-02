package org.epsda.system.service.converter;

import org.epsda.common.core.config.MapStructConfig;
import org.epsda.system.api.constants.SystemServiceConstants;
import org.epsda.system.api.vo.DictItemVO;
import org.epsda.system.api.vo.DictOptionVO;
import org.epsda.system.api.vo.DictTypeVO;
import org.epsda.system.service.entity.DictData;
import org.epsda.system.service.entity.DictType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统字典模块实体与视图对象 MapStruct 转换器
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:28
 * Package Name: org.epsda.system.service.converter
 * Project Name: epsda-java-base
 */
@Mapper(config = MapStructConfig.class)
public interface DictConverter {

    @Mapping(target = "builtin", source = "builtin", qualifiedByName = "flagToBoolean")
    DictTypeVO toDictTypeVO(DictType entity);

    @Mapping(target = "defaultItem", source = "defaultFlag", qualifiedByName = "flagToBoolean")
    DictItemVO toDictItemVO(DictData entity);

    @Mapping(target = "label", source = "itemLabel")
    @Mapping(target = "value", source = "itemValue")
    @Mapping(target = "defaultItem", source = "defaultFlag", qualifiedByName = "flagToBoolean")
    DictOptionVO toDictOptionVO(DictData entity);

    @Named("flagToBoolean")
    default Boolean flagToBoolean(Integer flag) {
        return flag != null && flag == SystemServiceConstants.FLAG_YES;
    }
}
