package org.epsda.common.security.filter;

/**
 * Created with IntelliJ IDEA.
 * Description: 网关动态签名 Nonce 防重放校验扩展接口
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:25
 * Package Name: org.epsda.common.security.filter
 * Project Name: epsda-java-base
 */
@FunctionalInterface
public interface NonceReplayChecker {

    /**
     * 尝试登记 Nonce，若该 Nonce 在有效期内首次出现则返回 {@code true}，重复出现返回 {@code false}
     *
     * @param nonce        请求头携带的随机串
     * @param expireMillis 有效期（毫秒）
     * @return 是否为首次使用
     */
    boolean tryAcquire(String nonce, long expireMillis);
}
