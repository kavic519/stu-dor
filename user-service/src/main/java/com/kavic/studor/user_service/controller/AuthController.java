package com.kavic.studor.user_service.controller;

import com.kavic.studor.user_service.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    /**
     * 用户登录
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        
        if (username == null || password == null) {
            return Map.of(
                "success", false,
                "message", "用户名和密码不能为空"
            );
        }
        
        return userService.login(username, password);
    }
    
    /**
     * 刷新token
     * POST /api/auth/refresh
     */
    @PostMapping("/refresh")
    public Map<String, Object> refreshToken(@RequestBody Map<String, String> refreshRequest) {
        String refreshToken = refreshRequest.get("refreshToken");
        
        if (refreshToken == null || refreshToken.isEmpty()) {
            return Map.of(
                "success", false,
                "message", "refreshToken不能为空"
            );
        }
        
        return userService.refreshToken(refreshToken);
    }
}
