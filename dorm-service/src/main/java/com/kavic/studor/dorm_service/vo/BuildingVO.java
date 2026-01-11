package com.kavic.studor.dorm_service.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 楼宇VO
 */
@Data
public class BuildingVO {
    
    /**
     * 楼宇ID
     */
    private Long id;
    
    /**
     * 楼宇编号
     */
    private String building_code;
    
    /**
     * 楼宇名称
     */
    private String building_name;
    
    /**
     * 楼宇类型：1-男生楼，2-女生楼，3-混合楼
     */
    private Integer building_type;
    
    /**
     * 楼宇类型描述
     */
    private String building_type_desc;
    
    /**
     * 总层数
     */
    private Integer total_floors;
    
    /**
     * 总房间数
     */
    private Integer total_rooms;
    
    /**
     * 楼宇描述
     */
    private String description;
    
    /**
     * 状态：0-停用，1-启用
     */
    private Integer status;
    
    /**
     * 状态描述
     */
    private String status_desc;
    
    /**
     * 创建时间
     */
    private LocalDateTime create_time;
    
    /**
     * 更新时间
     */
    private LocalDateTime update_time;
}
