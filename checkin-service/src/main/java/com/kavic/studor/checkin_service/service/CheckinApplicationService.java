package com.kavic.studor.checkin_service.service;

import com.kavic.studor.checkin_service.dto.CheckinApplicationDTO;
import com.kavic.studor.checkin_service.entity.AccommodationRecord;
import com.kavic.studor.checkin_service.entity.CheckinApplication;
import com.kavic.studor.checkin_service.enums.ApplicationStatus;
import com.kavic.studor.checkin_service.enums.ApplicationType;
import com.kavic.studor.checkin_service.enums.RecordStatus;
import com.kavic.studor.checkin_service.feign.UserServiceFeignClient;
import com.kavic.studor.checkin_service.repository.CheckinApplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 入住申请服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CheckinApplicationService {

    private final CheckinApplicationRepository checkinApplicationRepository;
    private final AccommodationRecordService accommodationRecordService;
    private final SwapApplicationService swapApplicationService;
    private final UserServiceFeignClient userServiceFeignClient;

    /**
     * 提交入住申请
     */
    @Transactional
    public Long submitApplication(CheckinApplicationDTO dto) {
        log.info("提交入住申请: {}", dto);
        
        Long studentId = dto.getStudentId();
        ApplicationType applicationType = dto.getApplicationType();
        
        // 验证学生是否存在且类型正确
        validateStudentExists(studentId);
        
        // 验证学生是否可以提交申请
        validateStudentCanSubmitApplication(studentId, applicationType);
        
        // 只处理入住申请
        if (!ApplicationType.CHECKIN.equals(applicationType)) {
            throw new IllegalArgumentException("此接口仅支持入住申请，调换申请请使用专用接口");
        }
        
        CheckinApplication application = new CheckinApplication();
        application.setStudentId(studentId);
        application.setApplicationType(applicationType);
        application.setPreferredBuildingType(dto.getPreferredBuildingType());
        application.setPreferredRoomType(dto.getPreferredRoomType());
        application.setReason(dto.getReason());
        application.setApplicationStatus(ApplicationStatus.PENDING);
        application.setCreateTime(LocalDateTime.now());
        application.setUpdateTime(LocalDateTime.now());
        application.setDeleted(0);

        checkinApplicationRepository.insert(application);
        return application.getId();
    }
    
    /**
     * 验证学生是否可以提交申请
     */
    private void validateStudentCanSubmitApplication(Long studentId, ApplicationType applicationType) {
        // 检查学生是否有待审核或已通过的申请
        List<CheckinApplication> existingApplications = checkinApplicationRepository.selectByStudentId(studentId);
        
        for (CheckinApplication app : existingApplications) {
            ApplicationStatus status = app.getApplicationStatus();
            
            // 如果有待审核的申请，不允许再次申请
            if (ApplicationStatus.PENDING.equals(status)) {
                throw new IllegalStateException("该学生有待审核的申请，无法再次提交申请");
            }
            
            // 如果有已通过的申请
            if (ApplicationStatus.APPROVED.equals(status)) {
                // 如果是入住申请，不允许再次申请入住
                if (ApplicationType.CHECKIN.equals(applicationType)) {
                    throw new IllegalStateException("该学生已有通过的入住申请，无法再次申请入住");
                }
                // 如果是调换申请，需要检查学生是否已有住宿记录
                if (ApplicationType.SWAP.equals(applicationType)) {
                    // 检查学生是否已有在住记录
                    List<AccommodationRecord> records = accommodationRecordService.getRecordsByStudentId(studentId);
                    boolean hasActiveRecord = records.stream()
                            .anyMatch(record -> RecordStatus.ACTIVE.equals(record.getRecordStatus()));
                    
                    if (!hasActiveRecord) {
                        throw new IllegalStateException("该学生没有在住记录，无法申请调换宿舍");
                    }
                }
            }
        }
        
        // 对于入住申请，还需要检查学生是否已有在住记录
        if (ApplicationType.CHECKIN.equals(applicationType)) {
            List<AccommodationRecord> records = accommodationRecordService.getRecordsByStudentId(studentId);
            boolean hasActiveRecord = records.stream()
                    .anyMatch(record -> RecordStatus.ACTIVE.equals(record.getRecordStatus()));
            
            if (hasActiveRecord) {
                throw new IllegalStateException("该学生已有在住记录，无法申请入住");
            }
        }
    }

    /**
     * 查询学生申请列表
     */
    public List<CheckinApplication> getApplicationsByStudentId(Long studentId) {
        return checkinApplicationRepository.selectByStudentId(studentId);
    }

    /**
     * 查询待审核申请列表
     */
    public List<CheckinApplication> getPendingApplications() {
        return checkinApplicationRepository.selectByStatus(ApplicationStatus.PENDING);
    }

    /**
     * 审核申请
     */
    @Transactional
    public boolean auditApplication(Long applicationId, ApplicationStatus status, Long auditUserId, String auditRemark) {
        CheckinApplication application = checkinApplicationRepository.selectById(applicationId);
        if (application == null || !ApplicationStatus.PENDING.equals(application.getApplicationStatus())) {
            return false;
        }
        
        // 验证审核人是否存在且类型正确（宿管或管理员）
        if (auditUserId != null) {
            validateAuditorExists(auditUserId);
        }

        log.info("审核申请: {}", application);
        int result = checkinApplicationRepository.updateStatus(
                applicationId, 
                status, 
                auditUserId, 
                auditRemark
        );
        
        return result > 0;
    }

    /**
     * 取消申请
     */
    @Transactional
    public boolean cancelApplication(Long applicationId, Long studentId) {
        CheckinApplication application = checkinApplicationRepository.selectById(applicationId);
        if (application == null || !application.getStudentId().equals(studentId)) {
            return false;
        }

        if (ApplicationStatus.PENDING.equals(application.getApplicationStatus())) {
            int result = checkinApplicationRepository.updateStatus(
                    applicationId, 
                    ApplicationStatus.CANCELLED, 
                    null, 
                    "用户取消"
            );
            return result > 0;
        }
        
        return false;
    }

    /**
     * 根据ID查询申请
     */
    public CheckinApplication getApplicationById(Long id) {
        return checkinApplicationRepository.selectById(id);
    }
    
    /**
     * 验证学生是否存在且类型正确
     */
    private void validateStudentExists(Long studentId) {
        try {
            Map<String, Object> result = userServiceFeignClient.isStudent(studentId);
            log.info("验证学生结果: {}", result);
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
     * 验证审核人是否存在且类型正确（宿管或管理员）
     */
    private void validateAuditorExists(Long auditorId) {
        try {
            Map<String, Object> result = userServiceFeignClient.isStaffOrAdmin(auditorId);
            if (result != null && Boolean.TRUE.equals(result.get("success"))) {
                Boolean isStaffOrAdmin = (Boolean) result.get("isStaffOrAdmin");
                if (isStaffOrAdmin != null && isStaffOrAdmin) {
                    return; // 验证通过
                }
            }
            throw new IllegalArgumentException("审核人不存在或不是有效宿管/管理员");
        } catch (Exception e) {
            log.error("验证审核人失败: {}", e.getMessage());
            throw new IllegalArgumentException("验证审核人信息失败: " + e.getMessage());
        }
    }
}
