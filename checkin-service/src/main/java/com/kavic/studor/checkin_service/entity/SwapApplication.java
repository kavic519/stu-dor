package com.kavic.studor.checkin_service.entity;

import com.kavic.studor.checkin_service.enums.ApplicationStatus;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 调换申请表实体
 */
@Data
public class SwapApplication {
    /**
     * 调换ID
     */
    private Long id;

    /**
     * 学生ID
     */
    private Long studentId;

    /**
     * 当前床位ID
     */
    private Long currentBedId;

    /**
     * 目标床位ID
     */
    private Long targetBedId;

    /**
     * 调换理由
     */
    private String swapReason;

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
