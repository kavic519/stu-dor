package com.kavic.studor.checkin_service.dto;

import com.kavic.studor.checkin_service.enums.ApplicationStatus;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 审核申请DTO
 */
@Data
public class AuditApplicationDTO {
    
    /**
     * 审核状态：1-已通过，2-已拒绝
     */
    @NotNull(message = "审核状态不能为空")
    private ApplicationStatus status;

    /**
     * 审核人ID
     */
    @NotNull(message = "审核人ID不能为空")
    private Long auditUserId;

    /**
     * 审核备注
     */
    private String auditRemark;
}
