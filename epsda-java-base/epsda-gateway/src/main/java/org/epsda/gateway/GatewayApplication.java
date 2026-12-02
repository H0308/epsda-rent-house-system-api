package org.epsda.gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

/**
 * Created with IntelliJ IDEA.
 * Description: 网关启动程序
 * Author: EPSDA
 * Date: 2026/11/17
 * Time: 19:46
 * Package Name: org.epsda.gateway
 * Project Name: epsda-java-base
 */
@Slf4j
@SpringBootApplication
public class GatewayApplication {

    @Value("${gateway.hmac.enabled}")
    private boolean enabled;

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void ready() {
        if (enabled) {
            log.info("Gateway HMAC enabled（网关HMAC动态签名已启用）");
        } else {
            log.info("Gateway HMAC disabled（网关HMAC动态签名已关闭）");
        }
    }
}
