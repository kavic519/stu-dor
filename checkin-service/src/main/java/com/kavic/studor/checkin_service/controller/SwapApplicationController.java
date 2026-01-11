package com.kavic.studor.checkin_service.controller;

import com.kavic.studor.checkin_service.dto.AuditApplicationDTO;
import com.kavic.studor.checkin_service.dto.SwapApplicationDTO;
import com.kavic.studor.checkin_service.entity.SwapApplication;
import com.kavic.studor.checkin_service.enums.ApplicationStatus;
import com.kavic.studor.checkin_service.service.SwapApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 调换申请控制器
 */
@RestController
@RequestMapping("/api/checkin/swap-applications")
@RequiredArgsConstructor
public class SwapApplicationController {

    private final SwapApplicationService swapApplicationService;

    /**
     * 提交调换申请
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> submitSwapApplication(@Valid @RequestBody SwapApplicationDTO dto) {
        try {
            Long applicationId = swapApplicationService.submitSwapApplication(dto);
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "调换申请提交成功");
            response.put("data", Map.of("applicationId", applicationId));
            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("code", 400);
            response.put("message", "调换申请提交失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("code", 500);
            response.put("message", "调换申请提交失败: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * 查询学生调换申请列表
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<Map<String, Object>> getSwapApplicationsByStudentId(@PathVariable Long studentId) {
        List<SwapApplication> applications = swapApplicationService.getSwapApplicationsByStudentId(studentId);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "查询成功，共找到 " + applications.size() + " 条调换申请记录");
        response.put("data", applications);
        return ResponseEntity.ok(response);
    }

    /**
     * 查询待审核调换申请列表
     */
    @GetMapping("/pending")
    public ResponseEntity<Map<String, Object>> getPendingSwapApplications() {
        List<SwapApplication> applications = swapApplicationService.getPendingSwapApplications();
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "查询成功，共找到 " + applications.size() + " 条待审核调换申请");
        response.put("data", applications);
        return ResponseEntity.ok(response);
    }

    /**
     * 审核调换申请
     */
    @PutMapping("/{id}/audit")
    public ResponseEntity<Map<String, Object>> auditSwapApplication(
            @PathVariable Long id,
            @Valid @RequestBody AuditApplicationDTO dto) {
        boolean success = swapApplicationService.auditSwapApplication(
                id, dto.getStatus(), dto.getAuditUserId(), dto.getAuditRemark());
        Map<String, Object> response = new HashMap<>();
        if (success) {
            response.put("code", 200);
            response.put("message", "调换申请审核成功");
            return ResponseEntity.ok(response);
        } else {
            response.put("code", 400);
            response.put("message", "调换申请审核失败，申请不存在或状态不正确");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 取消调换申请
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<Map<String, Object>> cancelSwapApplication(
            @PathVariable Long id,
            @RequestParam Long studentId) {
        boolean success = swapApplicationService.cancelSwapApplication(id, studentId);
        Map<String, Object> response = new HashMap<>();
        if (success) {
            response.put("code", 200);
            response.put("message", "调换申请取消成功");
            return ResponseEntity.ok(response);
        } else {
            response.put("code", 400);
            response.put("message", "调换申请取消失败，申请不存在或无权限");
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 根据ID查询调换申请
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getSwapApplicationById(@PathVariable Long id) {
        SwapApplication application = swapApplicationService.getSwapApplicationById(id);
        Map<String, Object> response = new HashMap<>();
        if (application != null) {
            response.put("code", 200);
            response.put("message", "查询成功");
            response.put("data", application);
            return ResponseEntity.ok(response);
        } else {
            response.put("code", 404);
            response.put("message", "调换申请不存在");
            return ResponseEntity.status(404).body(response);
        }
    }
}
