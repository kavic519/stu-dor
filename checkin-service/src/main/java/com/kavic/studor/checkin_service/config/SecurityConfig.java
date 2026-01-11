package com.kavic.studor.checkin_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 安全配置类 - 禁用安全认证（仅用于开发环境）
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authz -> authz
                .anyRequest().permitAll()  // 允许所有请求无需认证
            )
            .csrf(csrf -> csrf.disable())  // 禁用CSRF保护
            .headers(headers -> headers
                .frameOptions(frame -> frame.disable())  // 允许iframe嵌入
            );
        
        return http.build();
    }
}
