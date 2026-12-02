package org.epsda.common.swagger.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Created with IntelliJ IDEA.
 * Description: OpenAPI 与 Knife4j 接口文档配置属性
 * Author: EPSDA
 * Date: 2026/11/20
 * Time: 10:00
 * Package Name: org.epsda.common.swagger.config
 * Project Name: epsda-java-base
 */
@Data
@ConfigurationProperties(prefix = "epsda.swagger")
public class SwaggerProperties {

    /**
     * 是否开启当前模块的 OpenAPI 自动配置
     */
    private boolean enabled = true;

    /**
     * 文档标题，未配置时默认回退为当前微服务名称
     */
    private String title;

    /**
     * 文档描述
     */
    private String description = "epsda-java-base 接口文档";

    /**
     * 文档版本
     */
    private String version = "1.0.0";

    /**
     * 服务条款地址
     */
    private String termsOfService;

    /**
     * 联系人信息
     */
    private ContactProperties contact = new ContactProperties();

    /**
     * 许可证信息
     */
    private LicenseProperties license = new LicenseProperties();

    /**
     * 全局请求头鉴权配置
     */
    private SecurityProperties security = new SecurityProperties();

    /**
     * 文档联系人配置属性
     */
    @Data
    public static class ContactProperties {

        /**
         * 联系人名称
         */
        private String name;

        /**
         * 联系人邮箱
         */
        private String email;

        /**
         * 联系人主页地址
         */
        private String url;
    }

    /**
     * 文档许可证配置属性
     */
    @Data
    public static class LicenseProperties {

        /**
         * 许可证名称
         */
        private String name;

        /**
         * 许可证地址
         */
        private String url;
    }

    /**
     * 全局请求头鉴权配置属性（适配 Sa-Token 在线调试）
     */
    @Data
    public static class SecurityProperties {

        /**
         * 是否开启全局请求头鉴权
         */
        private boolean enabled = true;

        /**
         * OpenAPI 安全方案名称
         */
        private String schemeName = "Authorization";

        /**
         * 鉴权令牌对应的 HTTP 请求头名称
         */
        private String headerName = "Authorization";

        /**
         * 鉴权说明
         */
        private String description = "认证令牌（如 Sa-Token 令牌）";
    }
}
