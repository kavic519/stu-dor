package com.kavic.studor.checkin_service.feign.fallback;

import com.kavic.studor.checkin_service.feign.UserServiceFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务Feign客户端熔断降级处理类
 */
@Slf4j
@Component
public class UserServiceFeignClientFallback implements UserServiceFeignClient {

    @Override
    public Map<String, Object> validateUser(Long id, Integer userType) {
        log.warn("用户服务熔断降级：validateUser(id={}, userType={})", id, userType);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 503);
        result.put("message", "用户服务暂时不可用，请稍后重试");
        result.put("data", false);
        return result;
    }

    @Override
    public Map<String, Object> getUserInfo(Long id) {
        log.warn("用户服务熔断降级：getUserInfo(id={})", id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 503);
        result.put("message", "用户服务暂时不可用，无法获取用户信息");
        result.put("data", null);
        return result;
    }

    @Override
    public Map<String, Object> isStudent(Long id) {
        log.warn("用户服务熔断降级：isStudent(id={})", id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 503);
        result.put("message", "用户服务暂时不可用，无法验证学生身份");
        result.put("data", false);
        return result;
    }

    @Override
    public Map<String, Object> isStaffOrAdmin(Long id) {
        log.warn("用户服务熔断降级：isStaffOrAdmin(id={})", id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 503);
        result.put("message", "用户服务暂时不可用，无法验证管理员身份");
        result.put("data", false);
        return result;
    }

    @Override
    public Map<String, Object> getUserServicePortInfo() {
        log.warn("用户服务熔断降级：getUserServicePortInfo()");
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 503);
        result.put("message", "用户服务暂时不可用，无法获取端口信息");
        result.put("data", null);
        return result;
    }

    @Override
    public String getUserServicePortCheck() {
        log.warn("用户服务熔断降级：getUserServicePortCheck()");
        return "用户服务暂时不可用，无法获取端口信息";
    }
}
