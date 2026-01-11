package com.kavic.studor.dorm_service.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 宿舍实体类
 * 对应数据库表 dormitory
 */
@Data
public class Dormitory {
    
    /**
     * 宿舍ID
     */
    private Long id;
    
    /**
     * 楼宇ID
     */
    private Long buildingId;
    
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
    
    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    private Integer deleted;
    
    /**
     * 房间类型枚举
     */
    public enum RoomType {
        FOUR_PERSON(1, "四人间"),
        SIX_PERSON(2, "六人间"),
        EIGHT_PERSON(3, "八人间");
        
        private final Integer code;
        private final String desc;
        
        RoomType(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
        
        public static RoomType fromCode(Integer code) {
            for (RoomType type : RoomType.values()) {
                if (type.getCode().equals(code)) {
                    return type;
                }
            }
            return null;
        }
    }
    
    /**
     * 房间状态枚举
     */
    public enum RoomStatus {
        UNDER_MAINTENANCE(0, "维修中"),
        AVAILABLE(1, "可入住"),
        FULL(2, "已满员");
        
        private final Integer code;
        private final String desc;
        
        RoomStatus(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
        
        public static RoomStatus fromCode(Integer code) {
            for (RoomStatus status : RoomStatus.values()) {
                if (status.getCode().equals(code)) {
                    return status;
                }
            }
            return null;
        }
    }
}
