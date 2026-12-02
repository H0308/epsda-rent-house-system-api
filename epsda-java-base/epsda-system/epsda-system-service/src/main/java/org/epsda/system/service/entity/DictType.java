package org.epsda.system.service.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.epsda.common.mybatisplus.entity.BaseAuditEntity;

/**
 * Created with IntelliJ IDEA.
 * Description: 字典类型实体（对应 tb_dict_type 表）
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:28
 * Package Name: org.epsda.system.service.entity
 * Project Name: epsda-java-base
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DictType extends BaseAuditEntity {

    /**
     * 字典唯一编码（创建后不可修改）
     */
    private String dictCode;

    /**
     * 字典类型名称
     */
    private String dictName;

    /**
     * 状态（0 禁用，1 正常）
     */
    private Integer status;

    /**
     * 是否系统内置（0 否，1 是；内置字典禁止禁用或删除）
     */
    private Integer builtin;

    /**
     * 排序号
     */
    private Integer sort;

    /**
     * 备注
     */
    private String remark;
}
