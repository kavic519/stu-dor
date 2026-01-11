package com.kavic.studor.checkin_service.controller;

import com.kavic.studor.checkin_service.feign.DormServiceFeignClient;
import com.kavic.studor.checkin_service.feign.UserServiceFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 服务端口聚合控制器
 * 用于聚合所有微服务的端口信息
 */
@Slf4j
@RestController
@RequestMapping("/api/service-ports")
public class ServicePortAggregationController {

    @Autowired
    private UserServiceFeignClient userServiceFeignClient;

    @Autowired
    private DormServiceFeignClient dormServiceFeignClient;

    @Value("${server.port}")
    private String checkinServicePort;

    @Value("${spring.application.name}")
    private String checkinServiceName;

    private final ExecutorService executorService = Executors.newFixedThreadPool(3);

    /**
     * 获取所有服务的聚合端口信息
     */
    @GetMapping("/all")
    public Map<String, Object> getAllServicePorts() {
        log.info("开始获取所有服务的端口信息...");

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "成功获取所有服务端口信息");
        result.put("data", collectAllServicePorts());
        
        return result;
    }

    /**
     * 获取所有服务的简单端口检查
     */
    @GetMapping("/check-all")
    public String checkAllServicePorts() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== 所有服务端口检查 ===\n");
        
        // 获取checkin-service自身端口
        sb.append("1. ").append(checkinServiceName)
          .append(": 端口 ").append(checkinServicePort).append(" (本地)\n");
        
        try {
            // 异步获取user-service端口
            String userServicePort = userServiceFeignClient.getUserServicePortCheck();
            sb.append("2. user-service: ").append(userServicePort).append("\n");
        } catch (Exception e) {
            sb.append("2. user-service: 获取失败 - ").append(e.getMessage()).append("\n");
        }
        
        try {
            // 异步获取dorm-service端口
            String dormServicePort = dormServiceFeignClient.getDormServicePortCheck();
            sb.append("3. dorm-service: ").append(dormServicePort).append("\n");
        } catch (Exception e) {
            sb.append("3. dorm-service: 获取失败 - ").append(e.getMessage()).append("\n");
        }
        
        sb.append("=====================");
        return sb.toString();
    }

    /**
     * 异步获取所有服务的详细端口信息
     */
    @GetMapping("/all-async")
    public CompletableFuture<Map<String, Object>> getAllServicePortsAsync() {
        log.info("开始异步获取所有服务的端口信息...");

        CompletableFuture<Map<String, Object>> checkinServiceFuture = 
            CompletableFuture.supplyAsync(this::getCheckinServicePortInfo, executorService);
        
        CompletableFuture<Map<String, Object>> userServiceFuture = 
            CompletableFuture.supplyAsync(this::getUserServicePortInfo, executorService);
        
        CompletableFuture<Map<String, Object>> dormServiceFuture = 
            CompletableFuture.supplyAsync(this::getDormServicePortInfo, executorService);

        return CompletableFuture.allOf(checkinServiceFuture, userServiceFuture, dormServiceFuture)
            .thenApply(v -> {
                Map<String, Object> result = new HashMap<>();
                result.put("code", 200);
                result.put("message", "成功异步获取所有服务端口信息");
                
                Map<String, Object> data = new HashMap<>();
                try {
                    data.put("checkinService", checkinServiceFuture.get());
                } catch (Exception e) {
                    data.put("checkinService", createErrorResponse("checkin-service", e));
                }
                
                try {
                    data.put("userService", userServiceFuture.get());
                } catch (Exception e) {
                    data.put("userService", createErrorResponse("user-service", e));
                }
                
                try {
                    data.put("dormService", dormServiceFuture.get());
                } catch (Exception e) {
                    data.put("dormService", createErrorResponse("dorm-service", e));
                }
                
                result.put("data", data);
                return result;
            });
    }

    /**
     * 收集所有服务的端口信息
     */
    private Map<String, Object> collectAllServicePorts() {
        Map<String, Object> allPorts = new HashMap<>();
        
        // checkin-service自身端口信息
        allPorts.put("checkinService", getCheckinServicePortInfo());
        
        // user-service端口信息
        allPorts.put("userService", getUserServicePortInfo());
        
        // dorm-service端口信息
        allPorts.put("dormService", getDormServicePortInfo());
        
        return allPorts;
    }

    /**
     * 获取checkin-service自身端口信息
     */
    private Map<String, Object> getCheckinServicePortInfo() {
        Map<String, Object> portInfo = new HashMap<>();
        portInfo.put("serviceName", checkinServiceName);
        portInfo.put("port", checkinServicePort);
        portInfo.put("timestamp", System.currentTimeMillis());
        portInfo.put("status", "RUNNING");
        portInfo.put("source", "local");
        return portInfo;
    }

    /**
     * 获取user-service端口信息
     */
    private Map<String, Object> getUserServicePortInfo() {
        try {
            Map<String, Object> response = userServiceFeignClient.getUserServicePortInfo();
            if (response != null && response.containsKey("data")) {
                Map<String, Object> data = (Map<String, Object>) response.get("data");
                if (data != null) {
                    data.put("source", "feign");
                    return data;
                }
            }
            return createFallbackResponse("user-service");
        } catch (Exception e) {
            log.error("获取user-service端口信息失败: {}", e.getMessage());
            return createErrorResponse("user-service", e);
        }
    }

    /**
     * 获取dorm-service端口信息
     */
    private Map<String, Object> getDormServicePortInfo() {
        try {
            Map<String, Object> response = dormServiceFeignClient.getDormServicePortInfo();
            if (response != null && response.containsKey("data")) {
                Map<String, Object> data = (Map<String, Object>) response.get("data");
                if (data != null) {
                    data.put("source", "feign");
                    return data;
                }
            }
            return createFallbackResponse("dorm-service");
        } catch (Exception e) {
            log.error("获取dorm-service端口信息失败: {}", e.getMessage());
            return createErrorResponse("dorm-service", e);
        }
    }

    /**
     * 创建降级响应
     */
    private Map<String, Object> createFallbackResponse(String serviceName) {
        Map<String, Object> fallback = new HashMap<>();
        fallback.put("serviceName", serviceName);
        fallback.put("port", "unknown");
        fallback.put("timestamp", System.currentTimeMillis());
        fallback.put("status", "UNAVAILABLE");
        fallback.put("source", "fallback");
        fallback.put("message", "服务暂时不可用，使用降级响应");
        return fallback;
    }

    /**
     * 创建错误响应
     */
    private Map<String, Object> createErrorResponse(String serviceName, Exception e) {
        Map<String, Object> error = new HashMap<>();
        error.put("serviceName", serviceName);
        error.put("port", "error");
        error.put("timestamp", System.currentTimeMillis());
        error.put("status", "ERROR");
        error.put("source", "error");
        error.put("message", "获取服务端口信息失败: " + e.getMessage());
        return error;
    }
}
