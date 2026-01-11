package com.kavic.studor.api_gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 降级控制器
 * 处理熔断降级请求
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/user")
    public ResponseEntity<Map<String, Object>> userServiceFallback() {
        return createFallbackResponse("用户服务暂时不可用，请稍后重试");
    }

    @GetMapping("/dorm")
    public ResponseEntity<Map<String, Object>> dormServiceFallback() {
        return createFallbackResponse("宿舍服务暂时不可用，请稍后重试");
    }

    @GetMapping("/checkin")
    public ResponseEntity<Map<String, Object>> checkinServiceFallback() {
        return createFallbackResponse("入住服务暂时不可用，请稍后重试");
    }

    @GetMapping("/default")
    public ResponseEntity<Map<String, Object>> defaultFallback() {
        return createFallbackResponse("服务暂时不可用，请稍后重试");
    }

    private ResponseEntity<Map<String, Object>> createFallbackResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", HttpStatus.SERVICE_UNAVAILABLE.value());
        response.put("message", message);
        response.put("data", null);
        response.put("timestamp", System.currentTimeMillis());
        
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
    }
}
