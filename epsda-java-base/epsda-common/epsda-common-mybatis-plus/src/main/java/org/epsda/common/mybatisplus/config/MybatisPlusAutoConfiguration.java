package org.epsda.common.mybatisplus.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.BlockAttackInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.epsda.common.mybatisplus.constants.MybatisPlusConstants;
import org.epsda.common.mybatisplus.handler.AuditTimeAndAuditorMetaObjectHandler;
import org.epsda.common.mybatisplus.handler.CurrentAuditorProvider;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * Created with IntelliJ IDEA.
 * Description: MyBatis Plus 公共插件与字段填充自动配置
 * Author: EPSDA
 * Date: 2026/11/20
 * Time: 21:50
 * Package Name: org.epsda.common.mybatisplus.config
 * Project Name: epsda-java-base
 */
@AutoConfiguration
public class MybatisPlusAutoConfiguration {

    /**
     * 注册防全表更新与删除插件以及分页插件。
     *
     * @return MyBatis Plus 拦截器
     */
    @Bean
    @ConditionalOnMissingBean(MybatisPlusInterceptor.class)
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new BlockAttackInnerInterceptor());

        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        paginationInterceptor.setMaxLimit(MybatisPlusConstants.DEFAULT_MAX_PAGE_LIMIT);
        interceptor.addInnerInterceptor(paginationInterceptor);
        return interceptor;
    }

    /**
     * 注册审计时间与操作人自动填充处理器。
     *
     * @param currentAuditorProvider 可选的当前操作人提供器（由安全模块按多账号体系提供）
     * @return MyBatis Plus 元对象填充处理器
     */
    @Bean
    @ConditionalOnMissingBean(MetaObjectHandler.class)
    public MetaObjectHandler auditTimeAndAuditorMetaObjectHandler(
            ObjectProvider<CurrentAuditorProvider> currentAuditorProvider) {
        return new AuditTimeAndAuditorMetaObjectHandler(currentAuditorProvider.getIfAvailable());
    }
}
