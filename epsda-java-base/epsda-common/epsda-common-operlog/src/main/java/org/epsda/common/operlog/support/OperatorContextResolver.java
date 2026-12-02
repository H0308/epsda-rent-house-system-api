package org.epsda.common.operlog.support;

/**
 * Created with IntelliJ IDEA.
 * Description: 当前操作人上下文解析接口，解耦操作日志模块与具体鉴权框架
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:04
 * Package Name: org.epsda.common.operlog.support
 * Project Name: epsda-java-base
 */
public interface OperatorContextResolver {

    /**
     * 解析当前请求线程中的操作人快照
     *
     * @return 操作人上下文，未认证或无请求上下文时返回 {@code null}
     */
    OperatorContext resolveCurrentOperator();

    /**
     * 轻量操作人快照值对象
     *
     * @param accountType 账号体系（admin / user）
     * @param accountId   账号 ID
     * @param account     账号标识（通常为邮箱）
     * @param name        展示名称（通常为昵称）
     */
    record OperatorContext(String accountType, Long accountId, String account, String name) {
    }
}
