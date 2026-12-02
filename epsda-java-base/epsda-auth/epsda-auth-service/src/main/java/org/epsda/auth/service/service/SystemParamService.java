package org.epsda.auth.service.service;

import org.epsda.auth.api.constants.AuthConstants;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Created with IntelliJ IDEA.
 * Description: 鉴权服务读取系统参数服务接口（参数缺失或系统服务不可用时回退到本服务默认值）
 * Author: EPSDA
 * Date: 2026/12/02
 * Time: 14:00
 * Package Name: org.epsda.auth.service.service
 * Project Name: epsda-java-base
 */
public interface SystemParamService {

    /**
     * 获取默认头像地址
     *
     * @return 默认头像地址（未配置或读取失败时返回 epsda.auth.default-avatar-url 配置值）
     */
    String getDefaultAvatarUrl();

    /**
     * 判断是否开放普通用户注册
     *
     * @return 仅当参数值明确为 false 时返回 false（未配置或读取失败时视为开放）
     */
    boolean isUserRegisterEnabled();

    /**
     * 一次批量读取系统名称与指定邮件正文模板
     * <p>系统名称不可用时回退到默认系统名称；模板不存在、为空或缺少必需占位符时回退到默认模板。</p>
     *
     * @param templateKey     邮件模板参数键
     * @param defaultTemplate 默认模板
     * @param requiredVar     模板必须包含的变量名（如 code、password）
     * @return 系统名称与可用的邮件模板
     */
    MailTemplate getMailTemplate(String templateKey, String defaultTemplate, String requiredVar);

    /**
     * 邮件模板及其渲染所需的系统名称
     *
     * @param siteName 系统名称
     * @param template 邮件正文模板
     */
    record MailTemplate(String siteName, String template) {

        private static final Pattern PLACEHOLDER = Pattern.compile(AuthConstants.MAIL_PLACEHOLDER_REGEX);

        /**
         * 单次扫描替换模板中的占位符，{siteName} 自动填充，未知占位符原样保留
         *
         * @param variables 变量名与变量值映射
         * @return 渲染后的邮件正文
         */
        public String render(Map<String, String> variables) {
            Map<String, String> allVariables = new HashMap<>(variables);
            allVariables.put(AuthConstants.MAIL_VAR_SITE_NAME, siteName);
            return PLACEHOLDER.matcher(template).replaceAll(match -> {
                String value = allVariables.get(match.group(1));
                return Matcher.quoteReplacement(value != null ? value : match.group());
            });
        }
    }
}
