package com.kavic.studor.checkin_service.entity;

import com.kavic.studor.checkin_service.enums.RecordStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 住宿记录表实体
 */
@Data
public class AccommodationRecord {
    /**
     * 记录ID
     */
    private Long id;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 床位ID
     */
    private Long bedId;

    /**
     * 入住日期
     */
    private LocalDate checkinDate;

    /**
     * 预计退宿日期
     */
    private LocalDate expectedCheckoutDate;

    /**
     * 实际退宿日期
     */
    private LocalDate actualCheckoutDate;

    /**
     * 记录状态：1-在住，2-已退宿
     */
    private RecordStatus recordStatus;

    /**
     * 备注
     */
    private String remark;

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
}
