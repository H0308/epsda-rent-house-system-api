package org.epsda.common.mybatisplus.handler;

/**
 * Created with IntelliJ IDEA.
 * Description: 当前审计操作人 ID 提供接口，由安全模块按实际账号体系实现
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:48
 * Package Name: org.epsda.common.mybatisplus.handler
 * Project Name: epsda-java-base
 */
@FunctionalInterface
public interface CurrentAuditorProvider {

    /**
     * 获取当前请求上下文中的登录用户数字 ID，无上下文或未登录时返回 {@code null}
     *
     * @return 当前操作人 ID
     */
    Long getCurrentAuditorId();
}
