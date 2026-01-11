package com.kavic.studor.checkin_service.dto;

import com.kavic.studor.checkin_service.enums.ApplicationType;
import com.kavic.studor.checkin_service.enums.BuildingType;
import com.kavic.studor.checkin_service.enums.RoomType;
import lombok.Data;

import jakarta.validation.constraints.NotNull;

/**
 * 入住申请DTO
 */
@Data
public class CheckinApplicationDTO {
    
    /**
     * 学生ID
     */
    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    /**
     * 申请类型：1-入住申请，2-调换申请
     * 默认值为CHECKIN（入住申请）
     */
    private ApplicationType applicationType = ApplicationType.CHECKIN;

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
}
