package org.epsda.common.security.core;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.jwt.StpLogicJwtForSimple;
import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpLogic;
import org.epsda.common.security.constants.SecurityConstants;

/**
 * Created with IntelliJ IDEA.
 * Description: Sa-Token 多账号体系工具类（基于 JWT Simple 模式隔离管理员与普通用户会话）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 10:50
 * Package Name: org.epsda.common.security.core
 * Project Name: epsda-java-base
 */
public final class StpKit {

    /**
     * 管理员账号体系认证逻辑（JWT Simple 模式）
     */
    public static final StpLogic ADMIN = new StpLogicJwtForSimple(SecurityConstants.LOGIN_TYPE_ADMIN);

    /**
     * 普通用户账号体系认证逻辑（JWT Simple 模式）
     */
    public static final StpLogic USER = new StpLogicJwtForSimple(SecurityConstants.LOGIN_TYPE_USER);

    private StpKit() {
    }

    /**
     * 显式将所有多账号体系的 JWT Simple 认证逻辑注册至 {@link SaManager}，
     * 防止在类尚未加载前被框架默认创建非 JWT 模式的 {@link StpLogic}。
     */
    public static void registerAll() {
        SaManager.putStpLogic(ADMIN);
        SaManager.putStpLogic(USER);
    }

    /**
     * 根据账号体系标识解析对应的 {@link StpLogic}
     *
     * @param accountType 账号体系标识（{@code admin} 或 {@code user}）
     * @return 对应的认证逻辑实例
     */
    public static StpLogic resolveByAccountType(String accountType) {
        if (SecurityConstants.LOGIN_TYPE_ADMIN.equals(accountType)) {
            return ADMIN;
        }
        if (SecurityConstants.LOGIN_TYPE_USER.equals(accountType)) {
            return USER;
        }
        throw new IllegalArgumentException("不支持的账号体系类型：" + accountType);
    }

    /**
     * 获取当前请求上下文中已登录账号的数字 ID（依次探测管理员体系与普通用户体系）
     *
     * @return 当前登录账号 ID，无上下文或未登录时返回 {@code null}
     */
    public static Long getCurrentLoginIdOrNull() {
        if (!SaHolder.getContext().isValid()) {
            return null;
        }
        Long adminId = parseLoginId(ADMIN.getLoginIdDefaultNull());
        if (adminId != null) {
            return adminId;
        }
        return parseLoginId(USER.getLoginIdDefaultNull());
    }

    /**
     * 同步账号基础快照至 Sa-Token 账号级 Session（仅存 Redis，不写入 JWT Payload）
     *
     * @param stpLogic       目标账号体系认证逻辑
     * @param accountId      账号 ID
     * @param email          账号邮箱（为空时跳过写入）
     * @param nickname       账号昵称（为空时跳过写入）
     * @param createIfAbsent Session 不存在时是否自动创建（登录时传 {@code true}，资料修改时传 {@code false}）
     */
    public static void syncOperatorSnapshot(StpLogic stpLogic,
                                            Object accountId,
                                            String email,
                                            String nickname,
                                            boolean createIfAbsent) {
        if (stpLogic == null || accountId == null) {
            return;
        }
        SaSession session = stpLogic.getSessionByLoginId(accountId, createIfAbsent);
        if (session == null) {
            return;
        }
        if (email != null) {
            session.set(SecurityConstants.SESSION_KEY_ACCOUNT_EMAIL, email);
        }
        if (nickname != null) {
            session.set(SecurityConstants.SESSION_KEY_ACCOUNT_NICKNAME, nickname);
        }
    }

    /**
     * 获取当前请求上下文中的已登录操作人快照（依次探测管理员体系与普通用户体系）
     *
     * @return 操作人快照，无请求上下文或未登录时返回 {@code null}
     */
    public static OperatorSnapshot getCurrentOperatorOrNull() {
        if (!SaHolder.getContext().isValid()) {
            return null;
        }
        OperatorSnapshot adminOperator = resolveOperatorSnapshot(ADMIN, SecurityConstants.LOGIN_TYPE_ADMIN);
        if (adminOperator != null) {
            return adminOperator;
        }
        return resolveOperatorSnapshot(USER, SecurityConstants.LOGIN_TYPE_USER);
    }

    private static OperatorSnapshot resolveOperatorSnapshot(StpLogic stpLogic, String accountType) {
        Long loginId = parseLoginId(stpLogic.getLoginIdDefaultNull());
        if (loginId == null) {
            return null;
        }
        String email = null;
        String nickname = null;
        try {
            SaSession session = stpLogic.getSessionByLoginId(loginId, false);
            if (session != null) {
                email = session.getString(SecurityConstants.SESSION_KEY_ACCOUNT_EMAIL);
                nickname = session.getString(SecurityConstants.SESSION_KEY_ACCOUNT_NICKNAME);
            }
        } catch (Exception ignored) {
            // 旁路快照读取异常不影响主链路，退回仅返回账号体系与账号 ID
        }
        return new OperatorSnapshot(accountType, loginId, email, nickname);
    }

    private static Long parseLoginId(Object loginId) {
        if (loginId == null) {
            return null;
        }
        if (loginId instanceof Long id) {
            return id;
        }
        return Long.valueOf(loginId.toString());
    }

    /**
     * 当前登录操作人轻量快照
     *
     * @param accountType 账号体系（{@code admin} 或 {@code user}）
     * @param accountId   账号 ID
     * @param account     账号标识（通常为登录邮箱）
     * @param name        账号展示名称（通常为昵称）
     */
    public record OperatorSnapshot(String accountType, Long accountId, String account, String name) {
    }
}
