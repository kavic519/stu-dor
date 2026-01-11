package com.kavic.studor.dorm_service.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 楼宇实体类
 * 对应数据库表 building
 */
@Data
public class Building {
    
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
     * 创建时间
     */
    private LocalDateTime create_time;
    
    /**
     * 更新时间
     */
    private LocalDateTime update_time;
    
    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    private Integer deleted;
    
    /**
     * 楼宇类型枚举
     */
    public enum BuildingType {
        MALE(1, "男生楼"),
        FEMALE(2, "女生楼"),
        MIXED(3, "混合楼");
        
        private final Integer code;
        private final String desc;
        
        BuildingType(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
        
        public static BuildingType fromCode(Integer code) {
            for (BuildingType type : BuildingType.values()) {
                if (type.getCode().equals(code)) {
                    return type;
                }
            }
            return null;
        }
    }
    
    /**
     * 状态枚举
     */
    public enum Status {
        DISABLED(0, "停用"),
        ENABLED(1, "启用");
        
        private final Integer code;
        private final String desc;
        
        Status(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public Integer getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
        
        public static Status fromCode(Integer code) {
            for (Status status : Status.values()) {
                if (status.getCode().equals(code)) {
                    return status;
                }
            }
            return null;
        }
    }
}
