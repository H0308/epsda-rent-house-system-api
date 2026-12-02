package org.epsda.auth.service.service;

import org.epsda.auth.api.dto.CaptchaChallengeRequest;
import org.epsda.auth.api.dto.CaptchaPolicyRequest;
import org.epsda.auth.api.dto.CaptchaVerifyRequest;
import org.epsda.auth.api.enums.AccountType;
import org.epsda.auth.api.enums.CaptchaScene;
import org.epsda.auth.api.vo.CaptchaChallengeVO;
import org.epsda.auth.api.vo.CaptchaPolicyVO;
import org.epsda.auth.api.vo.CaptchaVerifyVO;

/**
 * Created with IntelliJ IDEA.
 * Description: 人机安全验证策略评估、挑战签发、轨迹核验与票据消费服务接口
 * Author: EPSDA
 * Date: 2026/11/29
 * Time: 11:42
 * Package Name: org.epsda.auth.service.service
 * Project Name: epsda-java-base
 */
public interface CaptchaService {

    /**
     * 查询指定场景与账号在当前风控状态下的安全验证策略
     *
     * @param request 策略查询请求
     * @return 是否需要触发人机验证及当前形态
     */
    CaptchaPolicyVO queryPolicy(CaptchaPolicyRequest request);

    /**
     * 生成新的人机安全验证挑战
     *
     * @param request 挑战请求
     * @return 挑战渲染数据
     */
    CaptchaChallengeVO generateChallenge(CaptchaChallengeRequest request);

    /**
     * 核验用户行为轨迹并签发短期一次性票据
     *
     * @param request 核验请求
     * @return 一次性通过票据
     */
    CaptchaVerifyVO verifyChallenge(CaptchaVerifyRequest request);

    /**
     * 在登录或发码入口核验并原子消费人机安全验证票据
     *
     * @param scene           业务场景
     * @param accountType     账号体系类型
     * @param normalizedEmail 归一化后的邮箱
     * @param captchaToken    前端提交的票据
     */
    void verifyRequiredTicket(CaptchaScene scene, AccountType accountType, String normalizedEmail, String captchaToken);

    /**
     * 记录当前客户端 IP 在指定账号体系下的密码登录失败次数（用于风险阶梯触发）
     *
     * @param accountType 账号体系类型
     */
    void recordPasswordLoginFailure(AccountType accountType);
}
