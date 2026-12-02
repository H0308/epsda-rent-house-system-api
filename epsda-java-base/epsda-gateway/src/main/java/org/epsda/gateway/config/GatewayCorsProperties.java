package org.epsda.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 网关全局 CORS 跨域配置属性
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 17:59
 * Package Name: org.epsda.gateway.config
 * Project Name: epsda-java-base
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties(prefix = "gateway.cors")
public class GatewayCorsProperties {

    private static final String WILDCARD = "*";
    private static final long DEFAULT_MAX_AGE_SECONDS = 3600L;

    /**
     * 是否开启网关全局跨域配置
     */
    private boolean enabled = true;

    /**
     * 允许跨域的来源匹配模式（配合 allowCredentials=true 使用，生产环境建议配置为具体前端域名）
     */
    private List<String> allowedOriginPatterns = List.of(WILDCARD);

    /**
     * 允许跨域的 HTTP 方法列表
     */
    private List<String> allowedMethods = List.of(
            HttpMethod.GET.name(),
            HttpMethod.POST.name(),
            HttpMethod.PUT.name(),
            HttpMethod.DELETE.name(),
            HttpMethod.PATCH.name(),
            HttpMethod.OPTIONS.name()
    );

    /**
     * 允许前端携带的请求头列表
     */
    private List<String> allowedHeaders = List.of(WILDCARD);

    /**
     * 允许前端读取的响应头列表
     */
    private List<String> exposedHeaders = List.of(HttpHeaders.AUTHORIZATION);

    /**
     * 是否允许携带凭证（Cookie / Authorization）
     */
    private boolean allowCredentials = true;

    /**
     * 预检请求缓存时间（秒）
     */
    private long maxAge = DEFAULT_MAX_AGE_SECONDS;
}
