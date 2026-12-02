package org.epsda.common.domain.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Created with IntelliJ IDEA.
 * Description: 接口通用响应码定义
 * Author: EPSDA
 * Date: 2026/11/20
 * Time: 21:31
 * Package Name: org.epsda.common.domain.enums
 * Project Name: epsda-java-base
 *
 * <p>错误码由来源标识、三位 HTTP 状态码和三位业务异常码组成。
 * A 表示请求错误，B 表示系统错误。业务异常码 000 表示该 HTTP 状态下的通用错误，
 * 细分异常从 001 起编号。成功码为 00000。</p>
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    /** 操作成功。 */
    SUCCESS("00000", "操作成功"),
    /** 请求参数错误。 */
    INVALID_PARAMETER("A400000", "请求参数错误"),
    /** 请求尚未通过身份认证。 */
    UNAUTHENTICATED("A401000", "请登录后重试"),
    /** 当前身份无权执行操作。 */
    FORBIDDEN("A403000", "无权执行此操作"),
    /** 请求的资源不存在。 */
    RESOURCE_NOT_FOUND("A404000", "资源不存在"),
    /** 请求方法不受支持。 */
    METHOD_NOT_ALLOWED("A405000", "请求方法不受支持"),
    /** 无法提供客户端要求的响应格式。 */
    NOT_ACCEPTABLE("A406000", "不支持请求的响应格式"),
    /** 操作与资源当前状态冲突。 */
    RESOURCE_CONFLICT("A409000", "操作与资源当前状态冲突"),
    /** 请求内容超过允许大小。 */
    CONTENT_TOO_LARGE("A413000", "请求内容超过允许大小"),
    /** 请求内容格式不受支持。 */
    UNSUPPORTED_MEDIA_TYPE("A415000", "不支持请求的内容格式"),
    /** 请求过于频繁。 */
    TOO_MANY_REQUESTS("A429000", "请求过于频繁，请稍后再试"),
    /** 验证码错误或已过期。 */
    AUTH_VERIFY_CODE_INVALID("A400001", "验证码错误或已过期"),
    /** 原密码错误。 */
    AUTH_OLD_PASSWORD_INCORRECT("A400002", "原密码错误"),
    /** 头像文件格式不受支持。 */
    AUTH_AVATAR_INVALID("A400003", "头像文件格式不受支持，仅支持常见图片格式"),
    /** 人机安全验证失败或已过期。 */
    AUTH_CAPTCHA_INVALID("A400004", "安全验证失败或已过期，请重新验证"),
    /** 账号或密码错误。 */
    AUTH_INVALID_CREDENTIALS("A401001", "邮箱或密码错误"),
    /** 账号已被禁用。 */
    AUTH_ACCOUNT_DISABLED("A403001", "账号已被禁用"),
    /** 请求来源签名校验失败。 */
    AUTH_GATEWAY_SIGNATURE_INVALID("A403002", "请求来源校验失败"),
    /** 系统内置角色受保护。 */
    AUTH_BUILTIN_ROLE_PROTECTED("A403003", "系统内置角色不允许修改或删除"),
    /** 禁止对当前登录账号执行敏感操作。 */
    AUTH_SELF_OPERATION_FORBIDDEN("A403004", "不允许对当前登录账号执行此操作"),
    /** 禁止越权操作更高权限目标或分配超出自身范围的权限。 */
    AUTH_PRIVILEGE_ESCALATION_FORBIDDEN("A403005", "无权操作更高权限目标或分配超出自身范围的权限"),
    /** 普通用户注册已关闭。 */
    AUTH_REGISTER_DISABLED("A403006", "用户注册暂未开放"),
    /** 账号不存在。 */
    AUTH_ACCOUNT_NOT_FOUND("A404001", "账号不存在"),
    /** 角色不存在。 */
    AUTH_ROLE_NOT_FOUND("A404002", "角色不存在"),
    /** 权限不存在。 */
    AUTH_PERMISSION_NOT_FOUND("A404003", "权限不存在"),
    /** 邮箱已被注册。 */
    AUTH_EMAIL_ALREADY_EXISTS("A409001", "邮箱已被注册"),
    /** 用户名已存在。 */
    AUTH_USERNAME_ALREADY_EXISTS("A409002", "用户名已存在"),
    /** 角色编码已存在。 */
    AUTH_ROLE_CODE_ALREADY_EXISTS("A409003", "角色编码已存在"),
    /** 权限标识已存在。 */
    AUTH_PERMISSION_CODE_ALREADY_EXISTS("A409004", "权限标识已存在"),
    /** 权限节点下存在子节点无法删除。 */
    AUTH_PERMISSION_HAS_CHILDREN("A409005", "当前权限存在子级节点，无法删除"),
    /** 需要完成人机安全验证。 */
    AUTH_CAPTCHA_REQUIRED("A428001", "请先完成安全验证"),
    /** 验证码发送过于频繁。 */
    AUTH_VERIFY_CODE_TOO_FREQUENT("A429001", "验证码发送过于频繁，请稍后再试"),
    /** 验证码今日发送次数已达上限。 */
    AUTH_VERIFY_CODE_DAILY_LIMIT("A429002", "今日验证码发送次数已达上限"),
    /** 登录失败次数过多触发锁定。 */
    AUTH_ACCOUNT_LOCKED("A429003", "登录失败次数过多，请稍后再试"),
    /** 密码重置操作过于频繁。 */
    AUTH_PASSWORD_RESET_TOO_FREQUENT("A429004", "密码重置过于频繁，请稍后再试"),
    /** 人机安全验证请求过于频繁。 */
    AUTH_CAPTCHA_TOO_FREQUENT("A429005", "安全验证请求过于频繁，请稍后再试"),
    /** 单次批量查询的字典编码数量超出限制。 */
    DICT_BATCH_CODE_LIMIT_EXCEEDED("A400101", "单次批量查询的字典编码数量超出限制"),
    /** 系统内置字典受保护。 */
    DICT_BUILTIN_PROTECTED("A403101", "系统内置字典不允许禁用或删除"),
    /** 字典类型不存在。 */
    DICT_TYPE_NOT_FOUND("A404101", "字典类型不存在"),
    /** 字典项不存在。 */
    DICT_ITEM_NOT_FOUND("A404102", "字典项不存在"),
    /** 字典类型编码已存在。 */
    DICT_TYPE_CODE_ALREADY_EXISTS("A409101", "字典类型编码已存在"),
    /** 字典类型下仍存在字典项无法删除。 */
    DICT_TYPE_HAS_ITEMS("A409102", "当前字典类型下存在字典项，无法删除"),
    /** 同一字典类型下字典值已存在。 */
    DICT_ITEM_VALUE_ALREADY_EXISTS("A409103", "同一字典类型下字典值已存在"),
    /** 操作日志清理保留天数不合法。 */
    OPER_LOG_CLEAN_DAYS_INVALID("A400201", "清理保留天数不合法"),
    /** 待删除的操作日志 ID 列表不能为空。 */
    OPER_LOG_DELETE_IDS_EMPTY("A400202", "待删除的操作日志 ID 列表不能为空"),
    /** 操作日志不存在。 */
    OPER_LOG_NOT_FOUND("A404201", "操作日志不存在"),
    /** 单次批量查询的参数键数量超出限制。 */
    PARAM_BATCH_KEY_LIMIT_EXCEEDED("A400301", "单次批量查询的参数键数量超出限制"),
    /** 参数值与声明的值类型不匹配。 */
    PARAM_VALUE_TYPE_MISMATCH("A400302", "参数值与值类型不匹配"),
    /** 系统内置参数受保护。 */
    PARAM_BUILTIN_PROTECTED("A403301", "系统内置参数不允许删除"),
    /** 系统参数不存在。 */
    PARAM_NOT_FOUND("A404301", "系统参数不存在"),
    /** 系统参数键已存在。 */
    PARAM_KEY_ALREADY_EXISTS("A409301", "系统参数键已存在"),
    /** 服务内部异常。 */
    SYSTEM_ERROR("B500000", "服务异常，请稍后重试"),
    /** 下游服务响应异常。 */
    BAD_GATEWAY("B502000", "下游服务响应异常"),
    /** 服务暂不可用。 */
    SERVICE_UNAVAILABLE("B503000", "服务暂不可用，请稍后重试"),
    /** 等待下游服务响应超时。 */
    GATEWAY_TIMEOUT("B504000", "下游服务响应超时，请稍后重试");

    private final String code;
    private final String message;

    /**
     * 获取响应码对应的 HTTP 状态值。
     *
     * @return HTTP 状态值
     */
    public int httpStatusValue() {
        return this == SUCCESS ? 200 : Integer.parseInt(code.substring(1, 4));
    }

    /**
     * 根据 HTTP 状态值选择通用错误码。未登记的状态按请求错误或系统错误返回通用码。
     *
     * @param status HTTP 状态值
     * @return 通用错误码
     */
    public static ResultCode forErrorStatus(int status) {
        for (ResultCode resultCode : values()) {
            if (resultCode != SUCCESS && resultCode.code.endsWith("000")
                    && resultCode.httpStatusValue() == status) {
                return resultCode;
            }
        }
        return status >= 500 ? SYSTEM_ERROR : INVALID_PARAMETER;
    }
}
