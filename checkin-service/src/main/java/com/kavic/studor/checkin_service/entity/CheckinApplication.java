package com.kavic.studor.checkin_service.entity;

import com.kavic.studor.checkin_service.enums.ApplicationStatus;
import com.kavic.studor.checkin_service.enums.ApplicationType;
import com.kavic.studor.checkin_service.enums.BuildingType;
import com.kavic.studor.checkin_service.enums.RoomType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 入住申请表实体
 */
@Data
public class CheckinApplication {
    /**
     * 申请ID
     */
    private Long id;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 申请类型：1-入住申请，2-调换申请
     */
    private ApplicationType applicationType;

    /**
     * 偏好楼宇类型：1-男生楼，2-女生楼
     */
    private BuildingType preferredBuildingType;

    /**
     * 偏好房间类型：1-四人间，2-六人间，3-八人间
     */
    private RoomType preferredRoomType;

    /**
     * 申请理由
     */
    private String reason;

    /**
     * 申请状态：0-待审核，1-已通过，2-已拒绝，3-已取消
     */
    private ApplicationStatus applicationStatus;

    /**
     * 审核人ID
     */
    private Long auditUserId;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 审核备注
     */
    private String auditRemark;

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
