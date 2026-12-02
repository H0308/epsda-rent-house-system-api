package org.epsda.common.swagger.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

/**
 * Created with IntelliJ IDEA.
 * Description: OpenAPI 与 Knife4j 自动装配配置类
 * Author: EPSDA
 * Date: 2026/11/20
 * Time: 10:00
 * Package Name: org.epsda.common.swagger.config
 * Project Name: epsda-java-base
 */
@AutoConfiguration
@ConditionalOnClass(OpenAPI.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET) // 确保只在Servlet Web应用可用，不会在WebFlux应用中
@ConditionalOnProperty(prefix = "epsda.swagger", name = "enabled", havingValue = "true", matchIfMissing = true)
@EnableConfigurationProperties(SwaggerProperties.class)
public class SwaggerAutoConfiguration {

    private static final String APPLICATION_NAME_PROPERTY = "spring.application.name";
    private static final String DEFAULT_TITLE = "epsda-java-base API";

    /**
     * 构建 OpenAPI 核心文档对象，业务服务可通过自定义 OpenAPI Bean 覆盖默认实现
     *
     * @param swaggerProperties 接口文档配置属性
     * @param environment       Spring 环境对象，用于读取默认服务名称
     * @return OpenAPI 实例
     */
    @Bean
    @ConditionalOnMissingBean(OpenAPI.class)
    public OpenAPI customOpenAPI(SwaggerProperties swaggerProperties, Environment environment) {
        OpenAPI openAPI = new OpenAPI().info(buildInfo(swaggerProperties, environment));
        applySecurity(openAPI, swaggerProperties.getSecurity());
        return openAPI;
    }

    /**
     * 构建接口文档基础信息
     *
     * @param swaggerProperties 接口文档配置属性
     * @param environment       Spring 环境对象
     * @return 文档 Info 对象
     */
    private Info buildInfo(SwaggerProperties swaggerProperties, Environment environment) {
        Info info = new Info()
                .title(resolveTitle(swaggerProperties, environment));

        if (StringUtils.hasText(swaggerProperties.getDescription())) {
            info.description(swaggerProperties.getDescription());
        }
        if (StringUtils.hasText(swaggerProperties.getVersion())) {
            info.version(swaggerProperties.getVersion());
        }
        if (StringUtils.hasText(swaggerProperties.getTermsOfService())) {
            info.termsOfService(swaggerProperties.getTermsOfService());
        }

        Contact contact = buildContact(swaggerProperties.getContact());
        if (contact != null) {
            info.contact(contact);
        }

        License license = buildLicense(swaggerProperties.getLicense());
        if (license != null) {
            info.license(license);
        }

        return info;
    }

    /**
     * 解析文档标题，优先级：显式配置标题 > spring.application.name > 默认标题
     *
     * @param swaggerProperties 接口文档配置属性
     * @param environment       Spring 环境对象
     * @return 文档标题
     */
    private String resolveTitle(SwaggerProperties swaggerProperties, Environment environment) {
        if (StringUtils.hasText(swaggerProperties.getTitle())) {
            return swaggerProperties.getTitle();
        }
        String applicationName = environment.getProperty(APPLICATION_NAME_PROPERTY);
        if (StringUtils.hasText(applicationName)) {
            return applicationName + " API";
        }
        return DEFAULT_TITLE;
    }

    /**
     * 构建联系人信息，全部属性为空时返回 null
     *
     * @param contactProperties 联系人配置属性
     * @return Contact 对象或 null
     */
    private Contact buildContact(SwaggerProperties.ContactProperties contactProperties) {
        if (contactProperties == null) {
            return null;
        }
        boolean hasName = StringUtils.hasText(contactProperties.getName());
        boolean hasEmail = StringUtils.hasText(contactProperties.getEmail());
        boolean hasUrl = StringUtils.hasText(contactProperties.getUrl());
        if (!hasName && !hasEmail && !hasUrl) {
            return null;
        }

        Contact contact = new Contact();
        if (hasName) {
            contact.name(contactProperties.getName());
        }
        if (hasEmail) {
            contact.email(contactProperties.getEmail());
        }
        if (hasUrl) {
            contact.url(contactProperties.getUrl());
        }
        return contact;
    }

    /**
     * 构建许可证信息，许可证名称为空时返回 null（OpenAPI 3 要求 License.name 为必填项）
     *
     * @param licenseProperties 许可证配置属性
     * @return License 对象或 null
     */
    private License buildLicense(SwaggerProperties.LicenseProperties licenseProperties) {
        if (licenseProperties == null || !StringUtils.hasText(licenseProperties.getName())) {
            return null;
        }
        License license = new License().name(licenseProperties.getName());
        if (StringUtils.hasText(licenseProperties.getUrl())) {
            license.url(licenseProperties.getUrl());
        }
        return license;
    }

    /**
     * 按配置附加全局请求头鉴权方案
     *
     * @param openAPI            OpenAPI 文档实例
     * @param securityProperties 鉴权配置属性
     */
    private void applySecurity(OpenAPI openAPI, SwaggerProperties.SecurityProperties securityProperties) {
        if (securityProperties == null || !securityProperties.isEnabled()) {
            return;
        }
        if (!StringUtils.hasText(securityProperties.getHeaderName())) {
            return;
        }

        String headerName = securityProperties.getHeaderName();
        String schemeName = StringUtils.hasText(securityProperties.getSchemeName())
                ? securityProperties.getSchemeName()
                : headerName;

        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.HEADER)
                .name(headerName);
        if (StringUtils.hasText(securityProperties.getDescription())) {
            securityScheme.description(securityProperties.getDescription());
        }

        openAPI.components(new Components().addSecuritySchemes(schemeName, securityScheme))
                .addSecurityItem(new SecurityRequirement().addList(schemeName));
    }
}
