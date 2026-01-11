package com.kavic.studor.dorm_service.vo;

import lombok.Data;

/**
 * 楼宇统计VO
 */
@Data
public class BuildingStatisticsVO {
    
    /**
     * 楼宇ID
     */
    private Long buildingId;
    
    /**
     * 总宿舍数
     */
    private Integer totalDormitories;
    
    /**
     * 可入住宿舍数
     */
    private Integer availableDormitories;
    
    /**
     * 已满员宿舍数
     */
    private Integer fullDormitories;
    
    /**
     * 总床位数
     */
    private Integer totalBeds;
    
    /**
     * 可用床位数
     */
    private Integer availableBeds;
    
    /**
     * 已占用床位数
     */
    private Integer occupiedBeds;
    
    /**
     * 维修中床位数
     */
    private Integer maintenanceBeds;
}
