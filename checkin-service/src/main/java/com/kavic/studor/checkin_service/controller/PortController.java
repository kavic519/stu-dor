package com.kavic.studor.checkin_service.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 端口信息控制器
 * 用于返回服务运行的端口信息
 */
@RestController
@RequestMapping("/api/port")
public class PortController {

    @Value("${server.port}")
    private String serverPort;

    @Value("${spring.application.name}")
    private String applicationName;

    /**
     * 获取服务端口信息
     */
    @GetMapping("/info")
    public Map<String, Object> getPortInfo() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "成功获取端口信息");
        result.put("data", createPortInfo());
        return result;
    }

    /**
     * 创建端口信息
     */
    private Map<String, Object> createPortInfo() {
        Map<String, Object> portInfo = new HashMap<>();
        portInfo.put("serviceName", applicationName);
        portInfo.put("port", serverPort);
        portInfo.put("timestamp", System.currentTimeMillis());
        portInfo.put("status", "RUNNING");
        return portInfo;
    }

    /**
     * 简单的端口检查接口
     */
    @GetMapping("/check")
    public String checkPort() {
        return "Service " + applicationName + " is running on port " + serverPort;
    }
}
