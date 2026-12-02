package org.epsda.system.service.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.epsda.common.mybatisplus.entity.BaseAuditEntity;

/**
 * Created with IntelliJ IDEA.
 * Description: 字典数据项实体（对应 tb_dict_data 表）
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:28
 * Package Name: org.epsda.system.service.entity
 * Project Name: epsda-java-base
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class DictData extends BaseAuditEntity {

    /**
     * 所属字典类型 ID（对应 tb_dict_type.id）
     */
    private Long dictTypeId;

    /**
     * 展示标签文案
     */
    private String itemLabel;

    /**
     * 业务存储值（同字典类型下唯一）
     */
    private String itemValue;

    /**
     * 前端展示标签语义（primary/success/info/warning/danger，空串为默认）
     */
    private String tagType;

    /**
     * 是否默认选项（0 否，1 是）
     */
    private Integer defaultFlag;

    /**
     * 排序号
     */
    private Integer sort;

    /**
     * 状态（0 禁用，1 正常）
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
