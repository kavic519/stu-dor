package com.kavic.studor.checkin_service.controller;

import com.kavic.studor.checkin_service.dto.AuditApplicationDTO;
import com.kavic.studor.checkin_service.dto.CheckinApplicationDTO;
import com.kavic.studor.checkin_service.entity.CheckinApplication;
import com.kavic.studor.checkin_service.enums.ApplicationStatus;
import com.kavic.studor.checkin_service.service.CheckinApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;



/**
 * 入住申请控制?
 */
@RestController
@RequestMapping("/api/checkin/applications")
@RequiredArgsConstructor
@Validated
public class CheckinApplicationController {

    private final CheckinApplicationService checkinApplicationService;

    /**
     * 提交入住申请
     * POST /api/checkin/applications
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> submitApplication(@Valid @RequestBody CheckinApplicationDTO dto) {
        try {
            Long applicationId = checkinApplicationService.submitApplication(dto);
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "申请提交成功");
            response.put("data", Map.of("applicationId", applicationId));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("code", 500);
            response.put("message", "申请提交失败: " + e.getMessage());
            
            return ResponseEntity.status(500).body(response);
        }
    }

    /**
     * 查询学生申请
     * GET /api/checkin/applications/student/{studentId}
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<Map<String, Object>> getStudentApplications(@PathVariable Long studentId) {
        List<CheckinApplication> applications = checkinApplicationService.getApplicationsByStudentId(studentId);
        
        Map<String, Object> response = new HashMap<>();
        if (applications.isEmpty()) {
            response.put("code", 200);
            response.put("message", "查询成功，该学生暂无申请记录");
            response.put("data", Collections.emptyList());
        } else {
            response.put("code", 200);
            response.put("message", "查询成功，共找到 " + applications.size() + " 条申请记录");
            response.put("data", applications);
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * 查询待审核申请
     * GET /api/checkin/applications/pending
     */
    @GetMapping("/pending")
    public ResponseEntity<Map<String, Object>> getPendingApplications() {
        List<CheckinApplication> applications = checkinApplicationService.getPendingApplications();
        
        Map<String, Object> response = new HashMap<>();
        if (applications.isEmpty()) {
            response.put("code", 200);
            response.put("message", "查询成功，暂无待审核申请");
            response.put("data", Collections.emptyList());
        } else {
            response.put("code", 200);
            response.put("message", "查询成功，共找到 " + applications.size() + " 条待审核申请");
            response.put("data", applications);
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * 审核申请
     * PUT /api/checkin/applications/{id}/audit
     */
    @PutMapping("/{id}/audit")
    public ResponseEntity<Map<String, Object>> auditApplication(
            @PathVariable Long id,
            @Valid @RequestBody AuditApplicationDTO dto) {
        
        boolean success = checkinApplicationService.auditApplication(
                id, dto.getStatus(), dto.getAuditUserId(), dto.getAuditRemark());
        
        Map<String, Object> response = new HashMap<>();
        if (success) {
            response.put("code", 200);
            response.put("message", "审核成功");
        } else {
            response.put("code", 400);
            response.put("message", "审核失败，申请不存在或状态不正确");
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * 取消申请
     * PUT /api/checkin/applications/{id}/cancel
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Map<String, Object>> cancelApplication(
            @PathVariable Long id,
            @RequestParam Long studentId) {
        
        boolean success = checkinApplicationService.cancelApplication(id, studentId);
        
        Map<String, Object> response = new HashMap<>();
        if (success) {
            response.put("code", 200);
            response.put("message", "取消成功");
        } else {
            response.put("code", 400);
            response.put("message", "取消失败，申请不存在或状态不正确");
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * 根据ID查询申请
     * GET /api/checkin/applications/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getApplicationById(@PathVariable Long id) {
        CheckinApplication application = checkinApplicationService.getApplicationById(id);
        
        Map<String, Object> response = new HashMap<>();
        if (application != null) {
            response.put("code", 200);
            response.put("message", "查询成功");
            response.put("data", application);
        } else {
            response.put("code", 404);
            response.put("message", "申请不存?");
        }
        
        return ResponseEntity.ok(response);
    }
}
