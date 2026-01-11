package com.kavic.studor.dorm_service.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 楼宇DTO
 */
@Data
public class BuildingDTO {
    
    /**
     * 楼宇ID（更新时使用）
     */
    private Long id;
    
    /**
     * 楼宇编号
     */
    @NotBlank(message = "楼宇编号不能为空")
    private String building_code;
    
    /**
     * 楼宇名称
     */
    @NotBlank(message = "楼宇名称不能为空")
    private String building_name;
    
    /**
     * 楼宇类型：1-男生楼，2-女生楼，3-混合楼
     */
    @NotNull(message = "楼宇类型不能为空")
    private Integer building_type;
    
    /**
     * 总层数
     */
    @NotNull(message = "总层数不能为空")
    private Integer total_floors;
    
    /**
     * 总房间数
     */
    @NotNull(message = "总房间数不能为空")
    private Integer total_rooms;
    
    /**
     * 楼宇描述
     */
    private String description;
    
    /**
     * 状态：0-停用，1-启用
     */
    private Integer status = 1;
}
