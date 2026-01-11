package com.kavic.studor.dorm_service.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 床位DTO
 */
@Data
public class BedDTO {
    
    /**
     * 床位ID（更新时使用）
     */
    private Long id;
    
    /**
     * 宿舍ID
     */
    @NotNull(message = "宿舍ID不能为空")
    private Long dormitoryId;
    
    /**
     * 床位号
     */
    @NotBlank(message = "床位号不能为空")
    private String bedNumber;
    
    /**
     * 床位状态：0-空闲，1-已分配，2-维修中
     */
    private Integer bedStatus = 0;
    
    /**
     * 学生ID
     */
    private Long studentId;
    
    /**
     * 床位描述
     */
    private String description;
}
