package com.kavic.studor.dorm_service.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 床位VO
 */
@Data
public class BedVO {
    
    /**
     * 床位ID
     */
    private Long id;
    
    /**
     * 宿舍ID
     */
    private Long dormitoryId;
    
    /**
     * 宿舍房间号
     */
    private String roomNumber;
    
    /**
     * 楼宇名称
     */
    private String buildingName;
    
    /**
     * 床位号
     */
    private String bedNumber;
    
    /**
     * 床位状态：0-空闲，1-已分配，2-维修中
     */
    private Integer bedStatus;
    
    /**
     * 床位状态描述
     */
    private String bedStatusDesc;
    
    /**
     * 学生ID
     */
    private Long studentId;
    
    /**
     * 学生姓名
     */
    private String studentName;
    
    /**
     * 床位描述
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
