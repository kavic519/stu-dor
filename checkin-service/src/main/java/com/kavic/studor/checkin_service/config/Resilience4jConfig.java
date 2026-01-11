package com.kavic.studor.checkin_service.config;

import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JConfigBuilder;
import org.springframework.cloud.client.circuitbreaker.Customizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

/**
 * Resilience4j Circuit Breaker 配置类
 * 为Feign客户端提供熔断降级功能
 */
@Configuration
public class Resilience4jConfig {

    /**
     * 配置默认的Circuit Breaker
     */
    @Bean
    public Customizer<Resilience4JCircuitBreakerFactory> defaultCustomizer() {
        return factory -> factory.configureDefault(id -> new Resilience4JConfigBuilder(id)
                .circuitBreakerConfig(CircuitBreakerConfig.custom()
                        // 失败率阈值，超过50%失败率触发熔断
                        .failureRateThreshold(50)
                        // 熔断器从打开到半开状态的等待时间
                        .waitDurationInOpenState(Duration.ofSeconds(10))
                        // 滑动窗口大小
                        .slidingWindowSize(10)
                        // 最小调用次数，在计算失败率之前需要的最小调用次数
                        .minimumNumberOfCalls(5)
                        // 允许的慢调用率百分比
                        .slowCallRateThreshold(50)
                        // 慢调用持续时间阈值
                        .slowCallDurationThreshold(Duration.ofSeconds(2))
                        // 是否启用熔断器
                        .enableAutomaticTransitionFromOpenToHalfOpen()
                        .build())
                .timeLimiterConfig(TimeLimiterConfig.custom()
                        // 超时时间
                        .timeoutDuration(Duration.ofSeconds(3))
                        .build())
                .build());
    }

    /**
     * 为用户服务配置特定的Circuit Breaker
     */
    @Bean
    public Customizer<Resilience4JCircuitBreakerFactory> userServiceCustomizer() {
        return factory -> factory.configure(builder -> builder
                .circuitBreakerConfig(CircuitBreakerConfig.custom()
                        .failureRateThreshold(40)
                        .waitDurationInOpenState(Duration.ofSeconds(15))
                        .slidingWindowSize(20)
                        .minimumNumberOfCalls(10)
                        .slowCallRateThreshold(30)
                        .slowCallDurationThreshold(Duration.ofSeconds(3))
                        .build())
                .timeLimiterConfig(TimeLimiterConfig.custom()
                        .timeoutDuration(Duration.ofSeconds(5))
                        .build()), "userService");
    }

    /**
     * 为宿舍服务配置特定的Circuit Breaker
     */
    @Bean
    public Customizer<Resilience4JCircuitBreakerFactory> dormServiceCustomizer() {
        return factory -> factory.configure(builder -> builder
                .circuitBreakerConfig(CircuitBreakerConfig.custom()
                        .failureRateThreshold(30)
                        .waitDurationInOpenState(Duration.ofSeconds(20))
                        .slidingWindowSize(15)
                        .minimumNumberOfCalls(8)
                        .slowCallRateThreshold(25)
                        .slowCallDurationThreshold(Duration.ofSeconds(4))
                        .build())
                .timeLimiterConfig(TimeLimiterConfig.custom()
                        .timeoutDuration(Duration.ofSeconds(6))
                        .build()), "dormService");
    }
}
