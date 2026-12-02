package org.epsda.system.service;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Created with IntelliJ IDEA.
 * Description: 系统基础元数据服务启动类
 * Author: EPSDA
 * Date: 2026/11/28
 * Time: 14:28
 * Package Name: org.epsda.system.service
 * Project Name: epsda-java-base
 */
@MapperScan("org.epsda.system.service.mapper")
@SpringBootApplication
public class SystemServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SystemServiceApplication.class, args);
    }
}
