package com.kavic.studor.dorm_service.controller;

import com.kavic.studor.dorm_service.service.BedService;
import com.kavic.studor.dorm_service.service.BuildingService;
import com.kavic.studor.dorm_service.service.DormitoryService;
import com.kavic.studor.dorm_service.vo.BedVO;
import com.kavic.studor.dorm_service.vo.BuildingVO;
import com.kavic.studor.dorm_service.vo.DormitoryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 宿舍服务Feign客户端控制器
 * 专门供其他微服务调用，用于验证床位、宿舍、楼宇信息
 */
@RestController
@RequestMapping("/api/feign/dorm")
public class DormFeignController {
    
    @Autowired
    private BedService bedService;
    
    @Autowired
    private DormitoryService dormitoryService;
    
    @Autowired
    private BuildingService buildingService;
    
    /**
     * 验证床位是否存在且状态正确
     * GET /api/feign/dorm/bed/validate/{id}/{expectedStatus}
     */
    @GetMapping("/bed/validate/{id}/{expectedStatus}")
    public Map<String, Object> validateBed(
            @PathVariable("id") Long id,
            @PathVariable("expectedStatus") Integer expectedStatus) {
        
        BedVO bed = bedService.getBedById(id);
        if (bed == null) {
            return Map.of(
                "success", false,
                "message", "床位不存在",
                "exists", false
            );
        }
        
        if (expectedStatus != null && bed.getBedStatus() != expectedStatus) {
            return Map.of(
                "success", false,
                "message", String.format("床位状态不匹配，期望状态：%d，实际状态：%d", expectedStatus, bed.getBedStatus()),
                "exists", true,
                "bedStatus", bed.getBedStatus(),
                "studentId", bed.getStudentId()
            );
        }
        
        return Map.of(
            "success", true,
            "message", "床位验证通过",
            "exists", true,
            "bed", Map.of(
                "id", bed.getId(),
                "bedNumber", bed.getBedNumber(),
                "bedStatus", bed.getBedStatus(),
                "studentId", bed.getStudentId(),
                "dormitoryId", bed.getDormitoryId()
            )
        );
    }
    
    /**
     * 检查床位是否可用（空闲状态）
     * GET /api/feign/dorm/bed/available/{id}
     */
    @GetMapping("/bed/available/{id}")
    public Map<String, Object> isBedAvailable(@PathVariable("id") Long id) {
        BedVO bed = bedService.getBedById(id);
        if (bed == null) {
            return Map.of(
                "success", false,
                "message", "床位不存在",
                "available", false
            );
        }
        
        boolean available = bed.getBedStatus() == 0; // 0表示空闲
        return Map.of(
            "success", true,
            "available", available,
            "message", available ? "床位可用" : "床位已被占用或维修中",
            "bedStatus", bed.getBedStatus(),
            "studentId", bed.getStudentId()
        );
    }
    
    /**
     * 获取床位信息
     * GET /api/feign/dorm/bed/info/{id}
     */
    @GetMapping("/bed/info/{id}")
    public Map<String, Object> getBedInfo(@PathVariable("id") Long id) {
        BedVO bed = bedService.getBedById(id);
        if (bed == null) {
            return Map.of(
                "success", false,
                "message", "床位不存在"
            );
        }
        
        return Map.of(
            "success", true,
            "data", Map.of(
                "id", bed.getId(),
                "bedNumber", bed.getBedNumber(),
                "bedStatus", bed.getBedStatus(),
                "studentId", bed.getStudentId(),
                "dormitoryId", bed.getDormitoryId(),
                "description", bed.getDescription()
            )
        );
    }
    
    /**
     * 更新床位状态（供其他服务调用）
     * PUT /api/feign/dorm/bed/status/{id}
     */
    @PutMapping("/bed/status/{id}")
    public Map<String, Object> updateBedStatus(
            @PathVariable("id") Long id,
            @RequestParam Integer bedStatus,
            @RequestParam(required = false) Long studentId) {
        
        try {
            bedService.updateBedStatus(id, bedStatus, studentId);
            return Map.of(
                "success", true,
                "message", "床位状态更新成功"
            );
        } catch (Exception e) {
            return Map.of(
                "success", false,
                "message", "床位状态更新失败: " + e.getMessage()
            );
        }
    }
    
    /**
     * 验证宿舍是否存在
     * GET /api/feign/dorm/dormitory/validate/{id}
     */
    @GetMapping("/dormitory/validate/{id}")
    public Map<String, Object> validateDormitory(@PathVariable("id") Long id) {
        DormitoryVO dormitory = dormitoryService.getDormitoryById(id);
        if (dormitory == null) {
            return Map.of(
                "success", false,
                "message", "宿舍不存在",
                "exists", false
            );
        }
        
        return Map.of(
            "success", true,
            "message", "宿舍验证通过",
            "exists", true,
            "dormitory", Map.of(
                "id", dormitory.getId(),
                "roomNumber", dormitory.getRoomNumber(),
                "roomType", dormitory.getRoomType(),
                "roomStatus", dormitory.getRoomStatus(),
                "totalBeds", dormitory.getTotalBeds(),
                "occupiedBeds", dormitory.getOccupiedBeds(),
                "buildingId", dormitory.getBuildingId()
            )
        );
    }
    
    /**
     * 验证楼宇是否存在
     * GET /api/feign/dorm/building/validate/{id}
     */
    @GetMapping("/building/validate/{id}")
    public Map<String, Object> validateBuilding(@PathVariable("id") Long id) {
        BuildingVO building = buildingService.getBuildingById(id);
        if (building == null) {
            return Map.of(
                "success", false,
                "message", "楼宇不存在",
                "exists", false
            );
        }
        
        return Map.of(
            "success", true,
            "message", "楼宇验证通过",
            "exists", true,
            "building", Map.of(
                "id", building.getId(),
                "buildingCode", building.getBuilding_code(),
                "buildingName", building.getBuilding_name(),
                "buildingType", building.getBuilding_type(),
                "status", building.getStatus()
            )
        );
    }
    
    /**
     * 检查学生是否已有分配的床位
     * GET /api/feign/dorm/bed/student/{studentId}
     */
    @GetMapping("/bed/student/{studentId}")
    public Map<String, Object> getBedByStudentId(@PathVariable("studentId") Long studentId) {
        BedVO bed = bedService.getBedByStudentId(studentId);
        if (bed == null) {
            return Map.of(
                "success", true,
                "hasBed", false,
                "message", "该学生没有分配床位"
            );
        }
        
        return Map.of(
            "success", true,
            "hasBed", true,
            "message", "该学生已有分配的床位",
            "bed", Map.of(
                "id", bed.getId(),
                "bedNumber", bed.getBedNumber(),
                "bedStatus", bed.getBedStatus(),
                "dormitoryId", bed.getDormitoryId()
            )
        );
    }
    
    /**
     * 获取宿舍服务的端口信息
     * GET /api/feign/dorm/port/info
     */
    @GetMapping("/port/info")
    public Map<String, Object> getPortInfo() {
        return Map.of(
            "code", 200,
            "message", "成功获取宿舍服务端口信息",
            "data", Map.of(
                "serviceName", "dorm-service",
                "port", "8082",
                "timestamp", System.currentTimeMillis(),
                "status", "RUNNING",
                "source", "feign"
            )
        );
    }
    
    /**
     * 获取宿舍服务的简单端口检查
     * GET /api/feign/dorm/port/check
     */
    @GetMapping("/port/check")
    public String getPortCheck() {
        return "Service dorm-service is running on port 8082";
    }
}
