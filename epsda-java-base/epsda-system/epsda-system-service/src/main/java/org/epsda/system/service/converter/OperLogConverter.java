package org.epsda.system.service.converter;

import org.epsda.common.core.config.MapStructConfig;
import org.epsda.common.operlog.model.OperLogEvent;
import org.epsda.system.api.vo.OperLogDetailVO;
import org.epsda.system.api.vo.OperLogPageVO;
import org.epsda.system.service.entity.OperLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Created with IntelliJ IDEA.
 * Description: 操作日志事件、实体与视图对象 MapStruct 转换器
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:18
 * Package Name: org.epsda.system.service.converter
 * Project Name: epsda-java-base
 */
@Mapper(config = MapStructConfig.class)
public interface OperLogConverter {

    @Mapping(target = "createUserId", source = "operatorId")
    OperLog toEntity(OperLogEvent event);

    OperLogPageVO toPageVO(OperLog entity);

    OperLogDetailVO toDetailVO(OperLog entity);
}
