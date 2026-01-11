package com.kavic.studor.api_gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 鉴权全局过滤器
 * 检查请求头中的Token并进行验证
 */
@Component
public class AuthenticationFilter implements GlobalFilter, Ordered {

    // 白名单路径，不需要鉴权
    private static final List<String> WHITE_LIST = List.of(
            "/api/auth/login",
            "/api/auth/refresh",
            "/actuator/health",
            "/fallback",
            "/api/service-ports"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        // 检查是否为白名单路径
        if (isWhiteList(path)) {
            return chain.filter(exchange);
        }

        // 从请求头中获取Token
        String token = request.getHeaders().getFirst("Authorization");
        
        if (token == null || !token.startsWith("Bearer ")) {
            return unauthorized(exchange, "Missing or invalid Authorization header");
        }

        // 提取Token并验证（这里简化验证，实际应调用用户服务或使用JWT）
        String jwtToken = token.substring(7);
        if (!validateToken(jwtToken)) {
            return unauthorized(exchange, "Invalid or expired token");
        }

        // 将用户信息添加到请求头中，传递给下游服务
        ServerHttpRequest mutatedRequest = request.mutate()
                .header("X-User-Id", extractUserId(jwtToken))
                .header("X-User-Role", extractUserRole(jwtToken))
                .build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    private boolean isWhiteList(String path) {
        return WHITE_LIST.stream().anyMatch(path::startsWith);
    }

    private boolean validateToken(String token) {
        // 这里应实现JWT验证逻辑，调用用户服务或本地验证
        // 简化实现：检查token不为空且长度合理
        return token != null && token.length() > 10;
    }

    private String extractUserId(String token) {
        // 从JWT中提取用户ID，这里返回模拟值
        return "user123";
    }

    private String extractUserRole(String token) {
        // 从JWT中提取用户角色，这里返回模拟值
        return "STUDENT";
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json");
        
        String body = String.format("{\"code\": 401, \"message\": \"%s\", \"data\": null}", message);
        byte[] bytes = body.getBytes();
        
        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
    }
}
