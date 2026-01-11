package com.kavic.studor.checkin_service.dto;

import com.kavic.studor.checkin_service.enums.ApplicationType;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 调换申请DTO
 */
@Data
public class SwapApplicationDTO {
    
    /**
     * 学生ID
     */
    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    /**
     * 申请类型：固定为SWAP（调换申请）
     */
    private ApplicationType applicationType = ApplicationType.SWAP;

    /**
     * 当前床位ID
     */
    @NotNull(message = "当前床位ID不能为空")
    private Long currentBedId;

    /**
     * 目标床位ID（可选）
     */
    private Long targetBedId;

    /**
     * 调换理由
     */
    private String swapReason;
}
