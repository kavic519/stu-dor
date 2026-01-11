package com.kavic.studor.checkin_service.controller;

import com.kavic.studor.checkin_service.dto.AllocationDTO;
import com.kavic.studor.checkin_service.entity.AccommodationRecord;
import com.kavic.studor.checkin_service.service.AccommodationRecordService;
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
 * 住宿记录控制?
 */
@RestController
@RequestMapping("/api/checkin/allocations")
@RequiredArgsConstructor
@Validated
public class AccommodationRecordController {

    private final AccommodationRecordService accommodationRecordService;

    /**
     * 分配床位
     * POST /api/checkin/allocations
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> allocateBed(@Valid @RequestBody AllocationDTO dto) {
        try {
            Long recordId = accommodationRecordService.allocateBed(dto);
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "床位分配成功");
            response.put("data", Map.of("recordId", recordId));
            
            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("code", 400);
            response.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 查询学生住宿记录
     * GET /api/checkin/allocations/student/{studentId}
     */
    @GetMapping("/student/{studentId}")
    public ResponseEntity<Map<String, Object>> getStudentRecords(@PathVariable Long studentId) {
        List<AccommodationRecord> records = accommodationRecordService.getRecordsByStudentId(studentId);
        
        Map<String, Object> response = new HashMap<>();
        if (records.isEmpty()) {
            response.put("code", 200);
            response.put("message", "查询成功，该学生暂无住宿记录");
            response.put("data", Collections.emptyList());
        } else {
            response.put("code", 200);
            response.put("message", "查询成功，共找到 " + records.size() + " 条住宿记录");
            response.put("data", records);
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * 办理退宿?
     * PUT /api/checkin/allocations/{id}/checkout
     */
    @PutMapping("/{id}/checkout")
    public ResponseEntity<Map<String, Object>> checkout(@PathVariable Long id) {
        boolean success = accommodationRecordService.checkout(id);
        
        Map<String, Object> response = new HashMap<>();
        if (success) {
            response.put("code", 200);
            response.put("message", "退宿办理成功");
        } else {
            response.put("code", 400);
            response.put("message", "退宿办理失败，记录不存在或状态不正确");
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * 根据ID查询住宿记录
     * GET /api/checkin/allocations/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getRecordById(@PathVariable Long id) {
        AccommodationRecord record = accommodationRecordService.getRecordById(id);
        
        Map<String, Object> response = new HashMap<>();
        if (record != null) {
            response.put("code", 200);
            response.put("message", "查询成功");
            response.put("data", record);
        } else {
            response.put("code", 404);
            response.put("message", "记录不存在");
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * 查询在住记录
     * GET /api/checkin/allocations/checked-in
     */
    @GetMapping("/checked-in")
    public ResponseEntity<Map<String, Object>> getCheckedInRecords() {
        List<AccommodationRecord> records = accommodationRecordService.getCheckedInRecords();
        
        Map<String, Object> response = new HashMap<>();
        if (records.isEmpty()) {
            response.put("code", 200);
            response.put("message", "查询成功，暂无在住记录");
            response.put("data", Collections.emptyList());
        } else {
            response.put("code", 200);
            response.put("message", "查询成功，共找到 " + records.size() + " 条在住记录");
            response.put("data", records);
        }
        
        return ResponseEntity.ok(response);
    }

    /**
     * 查询已退宿记录
     * GET /api/checkin/allocations/checked-out
     */
    @GetMapping("/checked-out")
    public ResponseEntity<Map<String, Object>> getCheckedOutRecords() {
        List<AccommodationRecord> records = accommodationRecordService.getCheckedOutRecords();
        
        Map<String, Object> response = new HashMap<>();
        if (records.isEmpty()) {
            response.put("code", 200);
            response.put("message", "查询成功，暂无已退宿记录");
            response.put("data", Collections.emptyList());
        } else {
            response.put("code", 200);
            response.put("message", "查询成功，共找到 " + records.size() + " 条已退宿记录");
            response.put("data", records);
        }
        
        return ResponseEntity.ok(response);
    }
}
