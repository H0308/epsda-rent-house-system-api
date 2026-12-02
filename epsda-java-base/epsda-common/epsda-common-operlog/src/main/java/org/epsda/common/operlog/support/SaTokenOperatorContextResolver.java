package org.epsda.common.operlog.support;

import org.epsda.common.security.core.StpKit;

/**
 * Created with IntelliJ IDEA.
 * Description: 基于 Sa-Token 多账号体系的操作人上下文解析实现
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 20:04
 * Package Name: org.epsda.common.operlog.support
 * Project Name: epsda-java-base
 */
public class SaTokenOperatorContextResolver implements OperatorContextResolver {

    @Override
    public OperatorContext resolveCurrentOperator() {
        StpKit.OperatorSnapshot snapshot = StpKit.getCurrentOperatorOrNull();
        if (snapshot == null) {
            return null;
        }
        return new OperatorContext(
                snapshot.accountType(),
                snapshot.accountId(),
                snapshot.account(),
                snapshot.name()
        );
    }
}
