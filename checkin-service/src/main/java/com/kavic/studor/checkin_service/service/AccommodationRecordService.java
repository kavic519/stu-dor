package com.kavic.studor.checkin_service.service;

import com.kavic.studor.checkin_service.dto.AllocationDTO;
import com.kavic.studor.checkin_service.entity.AccommodationRecord;
import com.kavic.studor.checkin_service.enums.RecordStatus;
import com.kavic.studor.checkin_service.feign.DormServiceFeignClient;
import com.kavic.studor.checkin_service.feign.UserServiceFeignClient;
import com.kavic.studor.checkin_service.repository.AccommodationRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 住宿记录服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccommodationRecordService {

    private final AccommodationRecordRepository accommodationRecordRepository;
    private final UserServiceFeignClient userServiceFeignClient;
    private final DormServiceFeignClient dormServiceFeignClient;

    /**
     * 分配床位
     */
    @Transactional
    public Long allocateBed(AllocationDTO dto) {
        log.info("分配床位: {}", dto);
        
        Long studentId = dto.getStudentId();
        Long bedId = dto.getBedId();
        
        // 验证学生是否存在且类型正确
        validateStudentExists(studentId);
        
        // 验证床位是否存在且可用
        validateBedAvailable(bedId);
        
        // 检查学生是否已有在住记录
        AccommodationRecord existingRecord = accommodationRecordRepository.selectByStudentIdAndStatus(
                studentId, RecordStatus.ACTIVE);
        
        if (existingRecord != null) {
            throw new IllegalStateException("该学生已有在住记录，无法再次分配床位");
        }

        // 检查床位是否已被占用
        AccommodationRecord bedRecord = accommodationRecordRepository.selectByBedId(bedId);
        if (bedRecord != null && RecordStatus.ACTIVE.equals(bedRecord.getRecordStatus())) {
            throw new IllegalStateException("该床位已被占用");
        }

        AccommodationRecord record = new AccommodationRecord();
        record.setStudentId(studentId);
        record.setBedId(bedId);
        record.setCheckinDate(dto.getCheckinDate());
        record.setExpectedCheckoutDate(dto.getExpectedCheckoutDate());
        record.setRecordStatus(RecordStatus.ACTIVE);
        record.setRemark(dto.getRemark());
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        record.setDeleted(0);

        accommodationRecordRepository.insert(record);
        
        // 更新床位状态为已分配
        updateBedStatus(bedId, 1, studentId);
        
        return record.getId();
    }

    /**
     * 查询学生住宿记录
     */
    public List<AccommodationRecord> getRecordsByStudentId(Long studentId) {
        return accommodationRecordRepository.selectByStudentId(studentId);
    }

    /**
     * 办理退宿
     */
    @Transactional
    public boolean checkout(Long recordId) {
        AccommodationRecord record = accommodationRecordRepository.selectById(recordId);
        if (record == null || !RecordStatus.ACTIVE.equals(record.getRecordStatus())) {
            return false;
        }

        int result = accommodationRecordRepository.updateStatus(
                recordId, 
                RecordStatus.CHECKED_OUT, 
                LocalDate.now().toString()
        );
        
        if (result > 0) {
            // 更新床位状态为空闲
            updateBedStatus(record.getBedId(), 0, null);
        }
        
        return result > 0;
    }

    /**
     * 根据ID查询住宿记录
     */
    public AccommodationRecord getRecordById(Long id) {
        return accommodationRecordRepository.selectById(id);
    }

    /**
     * 查询在住记录
     */
    public List<AccommodationRecord> getCheckedInRecords() {
        return accommodationRecordRepository.selectByStatus(RecordStatus.ACTIVE);
    }

    /**
     * 查询已退宿记录
     */
    public List<AccommodationRecord> getCheckedOutRecords() {
        return accommodationRecordRepository.selectByStatus(RecordStatus.CHECKED_OUT);
    }

    /**
     * 更新学生床位
     */
    @Transactional
    public boolean updateBedForStudent(Long studentId, Long newBedId) {
        // 验证学生是否存在
        validateStudentExists(studentId);
        
        // 验证新床位是否存在且可用
        validateBedAvailable(newBedId);
        
        // 检查目标床位是否已被占用
        AccommodationRecord bedRecord = accommodationRecordRepository.selectByBedId(newBedId);
        if (bedRecord != null && RecordStatus.ACTIVE.equals(bedRecord.getRecordStatus())) {
            return false;
        }

        // 获取学生当前床位
        AccommodationRecord currentRecord = accommodationRecordRepository.selectByStudentIdAndStatus(
                studentId, RecordStatus.ACTIVE);
        if (currentRecord == null) {
            return false;
        }
        
        Long currentBedId = currentRecord.getBedId();
        
        // 更新学生的床位
        int result = accommodationRecordRepository.updateBedForStudent(studentId, newBedId);
        
        if (result > 0) {
            // 更新原床位状态为空闲
            updateBedStatus(currentBedId, 0, null);
            // 更新新床位状态为已分配
            updateBedStatus(newBedId, 1, studentId);
        }
        
        return result > 0;
    }
    
    /**
     * 验证学生是否存在且类型正确
     */
    private void validateStudentExists(Long studentId) {
        try {
            Map<String, Object> result = userServiceFeignClient.isStudent(studentId);
            if (result != null && Boolean.TRUE.equals(result.get("success"))) {
                Boolean isStudent = (Boolean) result.get("isStudent");
                if (isStudent != null && isStudent) {
                    return; // 验证通过
                }
            }
            throw new IllegalArgumentException("学生不存在或不是有效学生");
        } catch (Exception e) {
            log.error("验证学生失败: {}", e.getMessage());
            throw new IllegalArgumentException("验证学生信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 验证床位是否存在且可用
     */
    private void validateBedAvailable(Long bedId) {
        try {
            Map<String, Object> result = dormServiceFeignClient.isBedAvailable(bedId);
            if (result != null && Boolean.TRUE.equals(result.get("success"))) {
                Boolean available = (Boolean) result.get("available");
                if (available != null && available) {
                    return; // 验证通过
                }
            }
            throw new IllegalArgumentException("床位不存在或不可用");
        } catch (Exception e) {
            log.error("验证床位失败: {}", e.getMessage());
            throw new IllegalArgumentException("验证床位信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新床位状态
     */
    private void updateBedStatus(Long bedId, Integer bedStatus, Long studentId) {
        try {
            Map<String, Object> result = dormServiceFeignClient.updateBedStatus(bedId, bedStatus, studentId);
            if (result == null || !Boolean.TRUE.equals(result.get("success"))) {
                log.warn("更新床位状态失败: bedId={}, status={}, studentId={}", bedId, bedStatus, studentId);
            }
        } catch (Exception e) {
            log.error("调用床位状态更新接口失败: {}", e.getMessage());
        }
    }
}
