package org.epsda.common.idempotent.support;

import jakarta.servlet.http.HttpServletRequest;
import org.epsda.common.idempotent.constants.IdempotentConstants;
import org.epsda.common.security.core.StpKit;

/**
 * Created with IntelliJ IDEA.
 * Description: 基于 Sa-Token 多账号体系的操作人标识解析实现
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 10:00
 * Package Name: org.epsda.common.idempotent.support
 * Project Name: epsda-java-base
 */
public class SaTokenIdempotentActorResolver implements IdempotentActorResolver {

    @Override
    public String resolveActor(HttpServletRequest request) {
        StpKit.OperatorSnapshot snapshot = StpKit.getCurrentOperatorOrNull();
        if (snapshot == null || snapshot.accountId() == null) {
            return null;
        }
        return snapshot.accountType() + IdempotentConstants.KEY_SEPARATOR + snapshot.accountId();
    }
}
