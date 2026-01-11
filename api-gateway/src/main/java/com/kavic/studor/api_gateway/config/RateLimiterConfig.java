package com.kavic.studor.api_gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

/**
 * 限流配置
 * 定义限流Key解析器
 */
@Configuration
public class RateLimiterConfig {

    /**
     * 用户级别的限流Key解析器
     * 根据请求头中的Authorization或用户IP进行限流
     */
    @Bean(name = "userKeyResolver")
    public KeyResolver userKeyResolver() {
        return exchange -> {
            // 优先使用用户ID进行限流
            String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
            if (userId != null && !userId.isEmpty()) {
                return Mono.just(userId);
            }
            
            // 如果没有用户ID，使用IP地址进行限流
            String ip = exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
            return Mono.just(ip);
        };
    }

    /**
     * 接口级别的限流Key解析器
     * 根据请求路径进行限流
     */
    @Bean(name = "apiKeyResolver")
    public KeyResolver apiKeyResolver() {
        return exchange -> Mono.just(exchange.getRequest().getPath().value());
    }

    /**
     * 全局限流Key解析器
     * 所有请求使用同一个Key（全局限流）
     */
    @Bean(name = "globalKeyResolver")
    public KeyResolver globalKeyResolver() {
        return exchange -> Mono.just("global");
    }
}
