package com.kavic.studor.checkin_service.feign;

import com.kavic.studor.checkin_service.feign.fallback.UserServiceFeignClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * 用户服务Feign客户端
 */
@FeignClient(
    name = "user-service", 
    path = "/api/feign/user",
    fallback = UserServiceFeignClientFallback.class
)
public interface UserServiceFeignClient {
    
    /**
     * 验证用户是否存在且类型正确
     */
    @GetMapping("/validate/{id}/{userType}")
    Map<String, Object> validateUser(
            @PathVariable("id") Long id,
            @PathVariable("userType") Integer userType);
    
    /**
     * 获取用户信息
     */
    @GetMapping("/info/{id}")
    Map<String, Object> getUserInfo(@PathVariable("id") Long id);
    
    /**
     * 检查用户是否为学生
     */
    @GetMapping("/is-student/{id}")
    Map<String, Object> isStudent(@PathVariable("id") Long id);
    
    /**
     * 检查用户是否为宿管或管理员
     */
    @GetMapping("/is-staff-or-admin/{id}")
    Map<String, Object> isStaffOrAdmin(@PathVariable("id") Long id);
    
    /**
     * 获取用户服务的端口信息
     */
    @GetMapping("/port/info")
    Map<String, Object> getUserServicePortInfo();
    
    /**
     * 获取用户服务的简单端口检查
     */
    @GetMapping("/port/check")
    String getUserServicePortCheck();
}
