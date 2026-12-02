package org.epsda.auth.service;

import org.epsda.system.api.feign.ParamInternalFeignClient;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Created with IntelliJ IDEA.
 * Description: 用户鉴权与 RBAC 服务启动类
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 11:05
 * Package Name: org.epsda.auth.service
 * Project Name: epsda-java-base
 */
@MapperScan("org.epsda.auth.service.mapper")
@EnableFeignClients(clients = ParamInternalFeignClient.class)
@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
