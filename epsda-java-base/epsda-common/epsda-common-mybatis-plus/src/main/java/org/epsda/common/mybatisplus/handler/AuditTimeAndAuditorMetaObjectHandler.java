package org.epsda.common.mybatisplus.handler;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.epsda.common.mybatisplus.constants.MybatisPlusConstants;

import java.time.LocalDateTime;

/**
 * Created with IntelliJ IDEA.
 * Description: 自动填充实体的创建和更新审计字段
 * Author: EPSDA
 * Date: 2026/11/20
 * Time: 21:50
 * Package Name: org.epsda.common.mybatisplus.handler
 * Project Name: epsda-java-base
 */
public class AuditTimeAndAuditorMetaObjectHandler implements MetaObjectHandler {

    private final CurrentAuditorProvider currentAuditorProvider;

    public AuditTimeAndAuditorMetaObjectHandler() {
        this(null);
    }

    public AuditTimeAndAuditorMetaObjectHandler(CurrentAuditorProvider currentAuditorProvider) {
        this.currentAuditorProvider = currentAuditorProvider;
    }

    @Override
    public void insertFill(MetaObject metaObject) {
        strictInsertFill(metaObject, MybatisPlusConstants.FIELD_CREATE_TIME, LocalDateTime.class, LocalDateTime.now());
        strictInsertFill(metaObject, MybatisPlusConstants.FIELD_CREATE_USER_ID, this::getCurrentUserId, Long.class);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        strictUpdateFill(metaObject, MybatisPlusConstants.FIELD_UPDATE_TIME, LocalDateTime.class, LocalDateTime.now());
        strictUpdateFill(metaObject, MybatisPlusConstants.FIELD_UPDATE_USER_ID, this::getCurrentUserId, Long.class);
    }

    /**
     * 获取当前登录人的数字 ID，优先使用安全模块注入的多账号操作人提供器，无请求上下文或未登录时返回空。
     *
     * @return 当前登录人 ID
     */
    private Long getCurrentUserId() {
        if (currentAuditorProvider != null) {
            return currentAuditorProvider.getCurrentAuditorId();
        }
        if (!SaHolder.getContext().isValid()) {
            return null;
        }
        Object loginId = StpUtil.getLoginIdDefaultNull();
        return loginId == null ? null : Long.valueOf(loginId.toString());
    }
}
