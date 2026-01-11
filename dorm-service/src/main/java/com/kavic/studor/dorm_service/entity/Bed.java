package com.kavic.studor.dorm_service.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 床位实体类
 * 对应数据库表 bed
 */
@Data
public class Bed {
    
    /**
     * 床位ID
     */
    private Long id;
    
    /**
     * 宿舍ID
     */
    private Long dormitoryId;
    
    /**
     * 床位号
     */
    private String bedNumber;
    
    /**
     * 床位状态：0-空闲，1-已分配，2-维修中
     */
    private Integer bedStatus;
    
    /**
     * 学生ID
     */
    private Long studentId;
    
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
    
    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    private Integer deleted;
    
    /**
     * 床位状态枚举
     */
    public enum BedStatus {
        AVAILABLE(0, "空闲"),
        OCCUPIED(1, "已分配"),
        UNDER_MAINTENANCE(2, "维修中");
        
        private final Integer code;
        private final String desc;
        
        BedStatus(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
        
        public static BedStatus fromCode(Integer code) {
            for (BedStatus status : BedStatus.values()) {
                if (status.getCode().equals(code)) {
                    return status;
                }
            }
            return null;
        }
    }
}
