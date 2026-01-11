package com.kavic.studor.checkin_service.service;

import com.kavic.studor.checkin_service.dto.SwapApplicationDTO;
import com.kavic.studor.checkin_service.entity.SwapApplication;
import com.kavic.studor.checkin_service.enums.ApplicationStatus;
import com.kavic.studor.checkin_service.enums.ApplicationType;
import com.kavic.studor.checkin_service.repository.SwapApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 调换申请服务
 */
@Service
@RequiredArgsConstructor
public class SwapApplicationService {

    private final SwapApplicationRepository swapApplicationRepository;
    private final AccommodationRecordService accommodationRecordService;

    /**
     * 提交调换申请
     */
    @Transactional
    public Long submitSwapApplication(SwapApplicationDTO dto) {
        // 验证学生当前是否有在住记录
        var currentRecord = accommodationRecordService.getRecordsByStudentId(dto.getStudentId())
                .stream()
                .filter(record -> record.getRecordStatus().getCode() == 1)
                .findFirst();
        
        if (currentRecord.isEmpty()) {
            throw new IllegalStateException("学生没有在住记录，无法申请调换");
        }

        // 检查学生是否有待审核的调换申请
        List<SwapApplication> allApplications = swapApplicationRepository.selectByStudentId(dto.getStudentId());
        boolean hasPendingApplication = allApplications.stream()
                .anyMatch(app -> ApplicationStatus.PENDING.equals(app.getApplicationStatus()));
        
        if (hasPendingApplication) {
            throw new IllegalStateException("学生有待审核的调换申请，请等待审核完成后再提交新申请");
        }

        // 验证当前床位是否正确
        if (!currentRecord.get().getBedId().equals(dto.getCurrentBedId())) {
            throw new IllegalStateException("当前床位ID与学生实际床位不匹配");
        }

        SwapApplication application = new SwapApplication();
        application.setStudentId(dto.getStudentId());
        application.setCurrentBedId(dto.getCurrentBedId());
        application.setTargetBedId(dto.getTargetBedId());
        application.setSwapReason(dto.getSwapReason());
        application.setApplicationStatus(ApplicationStatus.PENDING);
        application.setCreateTime(LocalDateTime.now());
        application.setUpdateTime(LocalDateTime.now());
        application.setDeleted(0);

        swapApplicationRepository.insert(application);
        return application.getId();
    }

    /**
     * 查询学生调换申请列表
     */
    public List<SwapApplication> getSwapApplicationsByStudentId(Long studentId) {
        return swapApplicationRepository.selectByStudentId(studentId);
    }

    /**
     * 查询待审核调换申请列表
     */
    public List<SwapApplication> getPendingSwapApplications() {
        return swapApplicationRepository.selectByStatus(ApplicationStatus.PENDING);
    }

    /**
     * 审核调换申请
     */
    @Transactional
    public boolean auditSwapApplication(Long applicationId, ApplicationStatus status, Long auditUserId, String auditRemark) {
        SwapApplication application = swapApplicationRepository.selectById(applicationId);
        if (application == null || !ApplicationStatus.PENDING.equals(application.getApplicationStatus())) {
            return false;
        }

        int result = swapApplicationRepository.updateStatus(
                applicationId, 
                status, 
                auditUserId, 
                auditRemark
        );
        
        // 如果审核通过，更新床位分配
        if (ApplicationStatus.APPROVED.equals(status) && application.getTargetBedId() != null) {
            // 更新学生的床位分配记录
            boolean updateSuccess = accommodationRecordService.updateBedForStudent(
                    application.getStudentId(), 
                    application.getTargetBedId()
            );
            
            if (!updateSuccess) {
                throw new IllegalStateException("更新床位分配失败，目标床位可能已被占用");
            }
        }
        
        return result > 0;
    }

    /**
     * 取消调换申请
     */
    @Transactional
    public boolean cancelSwapApplication(Long applicationId, Long studentId) {
        SwapApplication application = swapApplicationRepository.selectById(applicationId);
        if (application == null || !application.getStudentId().equals(studentId)) {
            return false;
        }

        if (ApplicationStatus.PENDING.equals(application.getApplicationStatus())) {
            int result = swapApplicationRepository.updateStatus(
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
     * 根据ID查询调换申请
     */
    public SwapApplication getSwapApplicationById(Long id) {
        return swapApplicationRepository.selectById(id);
    }
}
