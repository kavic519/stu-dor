package com.kavic.studor.user_service.controller;

import com.kavic.studor.user_service.entity.SysUser;
import com.kavic.studor.user_service.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户服务Feign客户端控制器
 * 专门供其他微服务调用，用于验证用户信息
 */
@RestController
@RequestMapping("/api/feign/user")
public class UserFeignController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserFeignController.class);
    
    @Autowired
    private UserService userService;
    
    /**
     * 验证用户是否存在且类型正确
     * GET /api/feign/user/validate/{id}/{userType}
     */
    @GetMapping("/validate/{id}/{userType}")
    public Map<String, Object> validateUser(
            @PathVariable("id") Long id,
            @PathVariable("userType") Integer userType) {
        
        SysUser user = userService.getUserById(id);
        if (user == null) {
            return Map.of(
                "success", false,
                "message", "用户不存在",
                "exists", false
            );
        }
        
        if (user.getUser_type() != userType) {
            return Map.of(
                "success", false,
                "message", String.format("用户类型不匹配，期望类型：%d，实际类型：%d", userType, user.getUser_type()),
                "exists", true,
                "userType", user.getUser_type()
            );
        }
        
        if (user.getStatus() != 1) {
            return Map.of(
                "success", false,
                "message", "用户状态异常，用户已被禁用",
                "exists", true,
                "status", user.getStatus()
            );
        }
        
        return Map.of(
            "success", true,
            "message", "用户验证通过",
            "exists", true,
            "userType", user.getUser_type(),
            "status", user.getStatus(),
            "user", Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "realName", user.getReal_name()
            )
        );
    }
    
    /**
     * 批量验证用户是否存在
     * POST /api/feign/user/validate/batch
     */
    @PostMapping("/validate/batch")
    public Map<String, Object> validateUsersBatch(@RequestBody Map<String, Object> request) {
        // 这里可以扩展为批量验证用户
        return Map.of(
            "success", true,
            "message", "批量验证接口待实现"
        );
    }
    
    /**
     * 获取用户信息（简化版，供其他服务使用）
     * GET /api/feign/user/info/{id}
     */
    @GetMapping("/info/{id}")
    public Map<String, Object> getUserInfo(@PathVariable("id") Long id) {
        SysUser user = userService.getUserById(id);
        if (user == null) {
            return Map.of(
                "success", false,
                "message", "用户不存在"
            );
        }
        
        return Map.of(
            "success", true,
            "data", Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "realName", user.getReal_name(),
                "userType", user.getUser_type(),
                "status", user.getStatus(),
                "email", user.getEmail(),
                "phone", user.getPhone()
            )
        );
    }
    
    /**
     * 检查用户是否为学生
     * GET /api/feign/user/is-student/{id}
     */
    @GetMapping("/is-student/{id}")
    public Map<String, Object> isStudent(@PathVariable("id") Long id) {
        try {
            logger.info("检查学生状态，用户ID: {}", id);
            SysUser user = userService.getUserById(id);
            if (user == null) {
                logger.warn("用户不存在，ID: {}", id);
                return Map.of(
                    "success", false,
                    "message", "用户不存在",
                    "isStudent", false
                );
            }
            
            logger.info("查询到用户: ID={}, username={}, userType={}, status={}", 
                user.getId(), user.getUsername(), user.getUser_type(), user.getStatus());
            
            // 检查userType是否为null
            if (user.getUser_type() == null) {
                logger.error("用户userType为null，ID: {}, username: {}", id, user.getUsername());
                return Map.of(
                    "success", false,
                    "message", "用户类型信息不完整",
                    "isStudent", false,
                    "userType", null,
                    "status", user.getStatus()
                );
            }
            
            // 检查status是否为null
            if (user.getStatus() == null) {
                logger.error("用户status为null，ID: {}, username: {}", id, user.getUsername());
                return Map.of(
                    "success", false,
                    "message", "用户状态信息不完整",
                    "isStudent", false,
                    "userType", user.getUser_type(),
                    "status", null
                );
            }
            
            boolean isStudent = user.getUser_type() == 1 && user.getStatus() == 1;
            logger.info("学生验证结果: isStudent={}, userType={}, status={}", 
                isStudent, user.getUser_type(), user.getStatus());
            
            return Map.of(
                "success", true,
                "isStudent", isStudent,
                "message", isStudent ? "用户是有效学生" : "用户不是有效学生",
                "userType", user.getUser_type(),
                "status", user.getStatus()
            );
        } catch (Exception e) {
            // 记录异常日志
            logger.error("检查学生状态失败，用户ID: {}", id, e);
            return Map.of(
                "success", false,
                "message", "服务器内部错误: " + e.getMessage(),
                "isStudent", false
            );
        }
    }
    
    /**
     * 检查用户是否为宿管或管理员
     * GET /api/feign/user/is-staff-or-admin/{id}
     */
    @GetMapping("/is-staff-or-admin/{id}")
    public Map<String, Object> isStaffOrAdmin(@PathVariable("id") Long id) {
        SysUser user = userService.getUserById(id);
        if (user == null) {
            return Map.of(
                "success", false,
                "message", "用户不存在",
                "isStaffOrAdmin", false
            );
        }
        
        boolean isStaffOrAdmin = (user.getUser_type() == 2 || user.getUser_type() == 3) && user.getStatus() == 1;
        return Map.of(
            "success", true,
            "isStaffOrAdmin", isStaffOrAdmin,
            "message", isStaffOrAdmin ? "用户是有效宿管或管理员" : "用户不是有效宿管或管理员"
        );
    }
    
    /**
     * 获取用户服务的端口信息
     * GET /api/feign/user/port/info
     */
    @GetMapping("/port/info")
    public Map<String, Object> getPortInfo() {
        return Map.of(
            "code", 200,
            "message", "成功获取用户服务端口信息",
            "data", Map.of(
                "serviceName", "user-service",
                "port", "8081",
                "timestamp", System.currentTimeMillis(),
                "status", "RUNNING",
                "source", "feign"
            )
        );
    }
    
    /**
     * 获取用户服务的简单端口检查
     * GET /api/feign/user/port/check
     */
    @GetMapping("/port/check")
    public String getPortCheck() {
        return "Service user-service is running on port 8081";
    }
}
