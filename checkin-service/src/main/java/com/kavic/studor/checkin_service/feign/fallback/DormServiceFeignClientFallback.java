package com.kavic.studor.checkin_service.feign.fallback;

import com.kavic.studor.checkin_service.feign.DormServiceFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 宿舍服务Feign客户端熔断降级处理类
 */
@Slf4j
@Component
public class DormServiceFeignClientFallback implements DormServiceFeignClient {

    @Override
    public Map<String, Object> validateBed(Long id, Integer expectedStatus) {
        log.warn("宿舍服务熔断降级：validateBed(id={}, expectedStatus={})", id, expectedStatus);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 503);
        result.put("message", "宿舍服务暂时不可用，无法验证床位");
        result.put("data", false);
        return result;
    }

    @Override
    public Map<String, Object> isBedAvailable(Long id) {
        log.warn("宿舍服务熔断降级：isBedAvailable(id={})", id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 503);
        result.put("message", "宿舍服务暂时不可用，无法检查床位可用性");
        result.put("data", false);
        return result;
    }

    @Override
    public Map<String, Object> getBedInfo(Long id) {
        log.warn("宿舍服务熔断降级：getBedInfo(id={})", id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 503);
        result.put("message", "宿舍服务暂时不可用，无法获取床位信息");
        result.put("data", null);
        return result;
    }

    @Override
    public Map<String, Object> updateBedStatus(Long id, Integer bedStatus, Long studentId) {
        log.warn("宿舍服务熔断降级：updateBedStatus(id={}, bedStatus={}, studentId={})", id, bedStatus, studentId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 503);
        result.put("message", "宿舍服务暂时不可用，无法更新床位状态");
        result.put("data", false);
        return result;
    }

    @Override
    public Map<String, Object> validateDormitory(Long id) {
        log.warn("宿舍服务熔断降级：validateDormitory(id={})", id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 503);
        result.put("message", "宿舍服务暂时不可用，无法验证宿舍");
        result.put("data", false);
        return result;
    }

    @Override
    public Map<String, Object> validateBuilding(Long id) {
        log.warn("宿舍服务熔断降级：validateBuilding(id={})", id);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 503);
        result.put("message", "宿舍服务暂时不可用，无法验证楼宇");
        result.put("data", false);
        return result;
    }

    @Override
    public Map<String, Object> getBedByStudentId(Long studentId) {
        log.warn("宿舍服务熔断降级：getBedByStudentId(studentId={})", studentId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 503);
        result.put("message", "宿舍服务暂时不可用，无法获取学生床位信息");
        result.put("data", null);
        return result;
    }

    @Override
    public Map<String, Object> getDormServicePortInfo() {
        log.warn("宿舍服务熔断降级：getDormServicePortInfo()");
        
        Map<String, Object> result = new HashMap<>();
        result.put("code", 503);
        result.put("message", "宿舍服务暂时不可用，无法获取端口信息");
        result.put("data", null);
        return result;
    }

    @Override
    public String getDormServicePortCheck() {
        log.warn("宿舍服务熔断降级：getDormServicePortCheck()");
        return "宿舍服务暂时不可用，无法获取端口信息";
    }
}
