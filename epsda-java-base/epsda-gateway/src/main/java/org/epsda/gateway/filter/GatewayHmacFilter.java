package org.epsda.gateway.filter;

import lombok.RequiredArgsConstructor;
import org.epsda.common.core.utils.HmacSignUtil;
import org.epsda.common.domain.constants.GatewayConstants;
import org.epsda.gateway.config.GatewayHmacProperties;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Created with IntelliJ IDEA.
 * Description: 网关全局 HMAC 动态签名过滤器，向下游请求注入防篡改、防重放签名请求头
 * Author: EPSDA
 * Date: 2026/11/17
 * Time: 20:00
 * Package Name: org.epsda.gateway.filter
 * Project Name: epsda-java-base
 */
@Component
@RequiredArgsConstructor
public class GatewayHmacFilter implements GlobalFilter, Ordered {

    private final GatewayHmacProperties gatewayHmacProperties;

    /**
     * 执行网关动态签名过滤逻辑：开启时生成并覆盖签名请求头，关闭时清除外部可能携带的签名请求头后放行
     *
     * @param exchange 当前服务请求交换对象
     * @param chain    网关过滤器链
     * @return 异步处理结果
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        if (!Boolean.TRUE.equals(gatewayHmacProperties.getEnabled())) {
            ServerHttpRequest sanitizedRequest = request.mutate()
                    .headers(headers -> {
                        headers.remove(GatewayConstants.HEADER_TIMESTAMP);
                        headers.remove(GatewayConstants.HEADER_NONCE);
                        headers.remove(GatewayConstants.HEADER_SIGNATURE);
                    })
                    .build();
            return chain.filter(exchange.mutate().request(sanitizedRequest).build());
        }

        String secret = gatewayHmacProperties.getSecret();
        if (!StringUtils.hasText(secret)) {
            return Mono.error(new IllegalStateException("已开启网关 HMAC 签名，但未配置有效的签名密钥"));
        }

        String timestamp = String.valueOf(System.currentTimeMillis());
        String nonce = UUID.randomUUID().toString().replace("-", "");
        String method = request.getMethod() != null ? request.getMethod().name() : "";
        String path = request.getURI().getPath();
        String payload = HmacSignUtil.buildSignPayload(timestamp, nonce, method, path);
        String signature = HmacSignUtil.sign(payload, secret);

        ServerHttpRequest signedRequest = request.mutate()
                .headers(headers -> {
                    headers.set(GatewayConstants.HEADER_TIMESTAMP, timestamp);
                    headers.set(GatewayConstants.HEADER_NONCE, nonce);
                    headers.set(GatewayConstants.HEADER_SIGNATURE, signature);
                })
                .build();

        return chain.filter(exchange.mutate().request(signedRequest).build());
    }

    /**
     * 获取过滤器执行顺序
     *
     * @return 过滤器优先级数值
     */
    @Override
    public int getOrder() {
        return GatewayConstants.FILTER_ORDER;
    }
}
