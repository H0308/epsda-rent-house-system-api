package org.epsda.common.core.config;

import org.mapstruct.InjectionStrategy;
import org.mapstruct.MapperConfig;
import org.mapstruct.MappingConstants;
import org.mapstruct.NullValueMappingStrategy;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

/**
 * Created with IntelliJ IDEA.
 * Description: MapStruct 全局公共映射配置
 * Author: EPSDA
 * Date: 2026/11/20
 * Time: 20:23
 * Package Name: org.epsda.common.core.config
 * Project Name: epsda-java-base
 */
@MapperConfig(
        // 生成 Spring Bean，便于业务层直接通过依赖注入使用转换器
        componentModel = MappingConstants.ComponentModel.SPRING,
        // 使用构造器注入，保持依赖不可变并便于单元测试
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        // 忽略目标对象中未映射的属性（如公共审计字段），严格场景可在具体 @Mapper 上覆盖
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        // 存在有损隐式类型转换时在编译期发出警告，避免静默截断
        typeConversionPolicy = ReportingPolicy.WARN,
        // 使用 @MappingTarget 进行增量更新时忽略源对象中的 null 属性，需要置空时通过 @BeanMapping 覆盖
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        // 集合入参为 null 时返回空集合而非 null，降低调用方空指针风险
        nullValueIterableMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT,
        // Map 入参为 null 时返回空 Map 而非 null，与集合空值策略保持一致
        nullValueMapMappingStrategy = NullValueMappingStrategy.RETURN_DEFAULT
)
public interface MapStructConfig {
}
