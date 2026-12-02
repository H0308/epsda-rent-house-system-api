package org.epsda.common.mybatisplus.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Created with IntelliJ IDEA.
 * Description: 带主键、审计字段与虚拟删除标识的基础实体类（主键策略与逻辑删除均交由 MyBatis Plus 全局配置管理）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:48
 * Package Name: org.epsda.common.mybatisplus.entity
 * Project Name: epsda-java-base
 */
@Data
public abstract class BaseAuditEntity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID（生成策略由 mybatis-plus.global-config.db-config.id-type 统一配置）
     */
    private Long id;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 创建人 ID
     */
    @TableField(fill = FieldFill.INSERT)
    private Long createUserId;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.UPDATE)
    private LocalDateTime updateTime;

    /**
     * 更新人 ID
     */
    @TableField(fill = FieldFill.UPDATE)
    private Long updateUserId;

    /**
     * 虚拟删除标识（由 mybatis-plus.global-config.db-config.logic-delete-field 全局管理：0 未删除，删除时置为主键 ID）
     */
    private Long deleted;
}
