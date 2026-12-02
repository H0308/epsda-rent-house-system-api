package org.epsda.auth.service.service;

import org.epsda.auth.api.dto.SendEmailCodeRequest;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.enums.VerifyCodeScene;

/**
 * Created with IntelliJ IDEA.
 * Description: 邮箱验证码生成、限流、异步发信与一次性核销服务接口
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:40
 * Package Name: org.epsda.auth.service.service
 * Project Name: epsda-java-base
 */
public interface VerifyCodeService {

    /**
     * 发送邮箱验证码（带冷却控制、单日限频与 RabbitMQ 异步投递）
     *
     * @param request 发码请求
     */
    void sendEmailCode(SendEmailCodeRequest request);

    /**
     * 校验并一次性消费邮箱验证码，超过最大失败次数后自动作废验证码
     *
     * @param accountType 账号体系
     * @param scene       业务场景
     * @param rawEmail    原始邮箱
     * @param inputCode   用户输入验证码
     */
    void verifyAndConsume(AccountType accountType, VerifyCodeScene scene, String rawEmail, String inputCode);

    /**
     * 规范化邮箱地址（去除首尾空格并转小写）
     *
     * @param email 原始邮箱
     * @return 规范化后的邮箱字符串
     */
    String normalizeEmail(String email);
}
