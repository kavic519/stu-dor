package com.kavic.studor.dorm_service.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 宿舍VO
 */
@Data
public class DormitoryVO {
    
    /**
     * 宿舍ID
     */
    private Long id;
    
    /**
     * 楼宇ID
     */
    private Long buildingId;
    
    /**
     * 楼宇名称
     */
    private String buildingName;
    
    /**
     * 楼宇编号
     */
    private String buildingCode;
    
    /**
     * 房间号
     */
    private String roomNumber;
    
    /**
     * 所在楼层
     */
    private Integer floor;
    
    /**
     * 房间类型：1-四人间，2-六人间，3-八人间
     */
    private Integer roomType;
    
    /**
     * 房间类型描述
     */
    private String roomTypeDesc;
    
    /**
     * 总床位数
     */
    private Integer totalBeds;
    
    /**
     * 已占用床位数
     */
    private Integer occupiedBeds;
    
    /**
     * 房间状态：0-维修中，1-可入住，2-已满员
     */
    private Integer roomStatus;
    
    /**
     * 房间状态描述
     */
    private String roomStatusDesc;
    
    /**
     * 房间描述
     */
    private String description;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
