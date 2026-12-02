package org.epsda.system.service.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.epsda.common.mybatisplus.entity.BaseAuditEntity;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统参数实体（对应 tb_sys_param 表）
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 10:00
 * Package Name: org.epsda.system.service.entity
 * Project Name: epsda-java-base
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysParam extends BaseAuditEntity {

    /**
     * 参数键（创建后不可修改）
     */
    private String paramKey;

    /**
     * 参数名称
     */
    private String paramName;

    /**
     * 参数值
     */
    private String paramValue;

    /**
     * 参数值类型（存储 ParamValueType 枚举名称，创建后不可修改）
     */
    private String valueType;

    /**
     * 是否系统内置（0 否，1 是；内置参数禁止删除）
     */
    private Integer builtin;

    /**
     * 备注
     */
    private String remark;
}
