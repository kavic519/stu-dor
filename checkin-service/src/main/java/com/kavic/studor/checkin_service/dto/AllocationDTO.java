package com.kavic.studor.checkin_service.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * 床位分配DTO
 */
@Data
public class AllocationDTO {
    
    /**
     * 学生ID
     */
    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    /**
     * 床位ID
     */
    @NotNull(message = "床位ID不能为空")
    private Long bedId;

    /**
     * 入住日期
     */
    @NotNull(message = "入住日期不能为空")
    private LocalDate checkinDate;

    /**
     * 预计退宿日期
     */
    private LocalDate expectedCheckoutDate;

    /**
     * 备注
     */
    private String remark;
}
