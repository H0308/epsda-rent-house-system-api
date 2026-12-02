package org.epsda.auth.service.service;

import org.epsda.auth.api.enums.AccountType;

/**
 * Created with IntelliJ IDEA.
 * Description: 随机密码生成、重置冷却防抖、邮件通知及登录锁定清理服务接口
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 21:15
 * Package Name: org.epsda.auth.service.service
 * Project Name: epsda-java-base
 */
public interface PasswordResetService {

    /**
     * 生成包含大小写字母与数字的密码学安全随机密码
     *
     * @return 随机明文密码
     */
    String generateRandomPassword();

    /**
     * 校验异步发信服务是否已启用（未启用时直接中断重置，避免覆盖原密码却无法发信）
     */
    void assertMailServiceAvailable();

    /**
     * 申请后台重置目标账号密码的防抖冷却锁
     *
     * @param accountType 目标账号体系
     * @param accountId   目标账号 ID
     */
    void acquireResetCooldown(AccountType accountType, Long accountId);

    /**
     * 释放后台重置目标账号密码的防抖冷却锁（用于异常回滚时清理）
     *
     * @param accountType 目标账号体系
     * @param accountId   目标账号 ID
     */
    void releaseResetCooldown(AccountType accountType, Long accountId);

    /**
     * 通过异步邮件向账号绑定邮箱发送重置后的随机密码
     *
     * @param email         接收邮箱
     * @param plainPassword 随机明文密码
     * @param byAdmin       是否为管理员后台代为重置
     */
    void sendResetPasswordMail(String email, String plainPassword, boolean byAdmin);

    /**
     * 清理对应账号因密码连续输错触发的 Redis 登录锁定计数
     *
     * @param accountType 账号体系
     * @param email       账号邮箱
     */
    void clearPasswordFailLock(AccountType accountType, String email);
}
