package com.kavic.studor.api_gateway.handler;

import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 全局异常处理器
 * 处理网关中的各种异常
 */
@Order(-1)
@Configuration
public class GlobalExceptionHandler implements ErrorWebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();
        
        // 设置响应头
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        // 根据异常类型设置状态码和错误信息
        HttpStatus status = determineHttpStatus(ex);
        String message = determineErrorMessage(ex);
        
        response.setStatusCode(status);
        
        // 构建错误响应体
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("code", status.value());
        errorResponse.put("message", message);
        errorResponse.put("path", exchange.getRequest().getPath().value());
        errorResponse.put("timestamp", System.currentTimeMillis());
        
        String jsonResponse = mapToJson(errorResponse);
        byte[] bytes = jsonResponse.getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        
        return response.writeWith(Mono.just(buffer));
    }

    private HttpStatus determineHttpStatus(Throwable ex) {
        if (ex instanceof NotFoundException) {
            return HttpStatus.NOT_FOUND;
        } else if (ex instanceof ResponseStatusException) {
            // 在Spring Boot 3.x中，getStatusCode()返回HttpStatusCode
            return HttpStatus.valueOf(((ResponseStatusException) ex).getStatusCode().value());
        } else if (ex instanceof IllegalArgumentException) {
            return HttpStatus.BAD_REQUEST;
        } else if (ex instanceof RuntimeException && ex.getMessage() != null && ex.getMessage().contains("Access denied")) {
            return HttpStatus.FORBIDDEN;
        } else if (ex instanceof RuntimeException && ex.getMessage() != null && ex.getMessage().contains("Authentication")) {
            return HttpStatus.UNAUTHORIZED;
        } else {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }

    private String determineErrorMessage(Throwable ex) {
        if (ex instanceof NotFoundException) {
            return "服务未找到，请检查服务是否正常运行";
        } else if (ex instanceof ResponseStatusException) {
            return ex.getMessage();
        } else if (ex instanceof IllegalArgumentException) {
            return "请求参数错误: " + ex.getMessage();
        } else if (ex instanceof RuntimeException && ex.getMessage() != null && ex.getMessage().contains("Access denied")) {
            return "访问被拒绝，权限不足";
        } else if (ex instanceof RuntimeException && ex.getMessage() != null && ex.getMessage().contains("Authentication")) {
            return "认证失败: " + ex.getMessage();
        } else {
            return "服务器内部错误: " + ex.getMessage();
        }
    }

    private String mapToJson(Map<String, Object> map) {
        try {
            // 简化JSON转换，实际项目中可以使用Jackson
            StringBuilder json = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                if (!first) {
                    json.append(",");
                }
                json.append("\"").append(entry.getKey()).append("\":");
                Object value = entry.getValue();
                if (value instanceof String) {
                    json.append("\"").append(value).append("\"");
                } else {
                    json.append(value);
                }
                first = false;
            }
            json.append("}");
            return json.toString();
        } catch (Exception e) {
            return "{\"code\":500,\"message\":\"JSON转换错误\"}";
        }
    }
}
