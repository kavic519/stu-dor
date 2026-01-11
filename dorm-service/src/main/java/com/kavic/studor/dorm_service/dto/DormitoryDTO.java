package com.kavic.studor.dorm_service.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 宿舍DTO
 */
@Data
public class DormitoryDTO {
    
    /**
     * 宿舍ID（更新时使用）
     */
    private Long id;
    
    /**
     * 楼宇ID
     */
    @NotNull(message = "楼宇ID不能为空")
    private Long buildingId;
    
    /**
     * 房间号
     */
    @NotBlank(message = "房间号不能为空")
    private String roomNumber;
    
    /**
     * 所在楼层
     */
    @NotNull(message = "所在楼层不能为空")
    private Integer floor;
    
    /**
     * 房间类型：1-四人间，2-六人间，3-八人间
     */
    @NotNull(message = "房间类型不能为空")
    private Integer roomType;
    
    /**
     * 总床位数
     */
    @NotNull(message = "总床位数不能为空")
    private Integer totalBeds;
    
    /**
     * 已占用床位数
     */
    private Integer occupiedBeds = 0;
    
    /**
     * 房间状态：0-维修中，1-可入住，2-已满员
     */
    private Integer roomStatus = 1;
    
    /**
     * 房间描述
     */
    private String description;
}
