package org.epsda.auth.service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Created with IntelliJ IDEA.
 * Description: 鉴权服务基础组件配置（注册 BCrypt 密码编码器）
 * Author: EPSDA
 * Date: 2026/11/27
 * Time: 16:52
 * Package Name: org.epsda.auth.service.config
 * Project Name: epsda-java-base
 */
@Configuration
public class AuthPasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
