package org.epsda.gateway.exception;

import lombok.extern.slf4j.Slf4j;
import org.epsda.common.core.utils.JsonUtil;
import org.epsda.common.domain.enums.ResultCode;
import org.epsda.common.domain.response.ResultWrapper;
import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.ErrorResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * Created with IntelliJ IDEA.
 * Description: 网关 WebFlux 统一异常处理
 * Author: EPSDA
 * Date: 2026/11/20
 * Time: 22:05
 * Package Name: org.epsda.gateway.exception
 * Project Name: epsda-java-base
 */
@Slf4j
@Component
@Order(-1)
public class GatewayExceptionHandler implements ErrorWebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable exception) {
        ServerHttpResponse response = exchange.getResponse();
        if (response.isCommitted()) {
            return Mono.error(exception);
        }

        HttpStatusCode status = HttpStatus.INTERNAL_SERVER_ERROR;
        if (exception instanceof ErrorResponse errorResponse) {
            status = errorResponse.getStatusCode();
            response.getHeaders().putAll(errorResponse.getHeaders());
        }

        if (status.is5xxServerError()) {
            log.error("网关处理请求时发生异常，路径：{}", exchange.getRequest().getURI().getPath(), exception);
        }

        ResultCode resultCode = ResultCode.forErrorStatus(status.value());
        byte[] body = JsonUtil.toJson(ResultWrapper.fail(resultCode)).getBytes(StandardCharsets.UTF_8);
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        response.getHeaders().setContentLength(body.length);
        return response.writeWith(Mono.fromSupplier(() -> response.bufferFactory().wrap(body)));
    }
}
