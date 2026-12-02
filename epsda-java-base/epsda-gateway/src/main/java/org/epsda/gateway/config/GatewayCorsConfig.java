package org.epsda.gateway.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

/**
 * Created with IntelliJ IDEA.
 * Description: 网关全局 CORS 过滤器配置（最高优先级执行，确保 OPTIONS 预检及 401/403 响应均正确返回跨域头）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 17:59
 * Package Name: org.epsda.gateway.config
 * Project Name: epsda-java-base
 */
@Configuration
@RequiredArgsConstructor
public class GatewayCorsConfig {

    private static final String ALL_PATH_PATTERN = "/**";

    private final GatewayCorsProperties gatewayCorsProperties;

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @ConditionalOnProperty(prefix = "gateway.cors", name = "enabled", havingValue = "true", matchIfMissing = true)
    public CorsWebFilter corsWebFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(gatewayCorsProperties.getAllowedOriginPatterns());
        config.setAllowedMethods(gatewayCorsProperties.getAllowedMethods());
        config.setAllowedHeaders(gatewayCorsProperties.getAllowedHeaders());
        config.setExposedHeaders(gatewayCorsProperties.getExposedHeaders());
        config.setAllowCredentials(gatewayCorsProperties.isAllowCredentials());
        config.setMaxAge(gatewayCorsProperties.getMaxAge());

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration(ALL_PATH_PATTERN, config);
        return new CorsWebFilter(source);
    }
}
