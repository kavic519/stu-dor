package com.kavic.studor.checkin_service.feign;

import com.kavic.studor.checkin_service.feign.fallback.DormServiceFeignClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 宿舍服务Feign客户端
 */
@FeignClient(
    name = "dorm-service", 
    path = "/api/feign/dorm",
    fallback = DormServiceFeignClientFallback.class
)
public interface DormServiceFeignClient {
    
    /**
     * 验证床位是否存在且状态正确
     */
    @GetMapping("/bed/validate/{id}/{expectedStatus}")
    Map<String, Object> validateBed(
            @PathVariable("id") Long id,
            @PathVariable("expectedStatus") Integer expectedStatus);
    
    /**
     * 检查床位是否可用
     */
    @GetMapping("/bed/available/{id}")
    Map<String, Object> isBedAvailable(@PathVariable("id") Long id);
    
    /**
     * 获取床位信息
     */
    @GetMapping("/bed/info/{id}")
    Map<String, Object> getBedInfo(@PathVariable("id") Long id);
    
    /**
     * 更新床位状态
     */
    @PutMapping("/bed/status/{id}")
    Map<String, Object> updateBedStatus(
            @PathVariable("id") Long id,
            @RequestParam Integer bedStatus,
            @RequestParam(required = false) Long studentId);
    
    /**
     * 验证宿舍是否存在
     */
    @GetMapping("/dormitory/validate/{id}")
    Map<String, Object> validateDormitory(@PathVariable("id") Long id);
    
    /**
     * 验证楼宇是否存在
     */
    @GetMapping("/building/validate/{id}")
    Map<String, Object> validateBuilding(@PathVariable("id") Long id);
    
    /**
     * 检查学生是否已有分配的床位
 */
    @GetMapping("/bed/student/{studentId}")
    Map<String, Object> getBedByStudentId(@PathVariable("studentId") Long studentId);
    
    /**
     * 获取宿舍服务的端口信息
     */
    @GetMapping("/port/info")
    Map<String, Object> getDormServicePortInfo();
    
    /**
     * 获取宿舍服务的简单端口检查
     */
    @GetMapping("/port/check")
    String getDormServicePortCheck();
}
