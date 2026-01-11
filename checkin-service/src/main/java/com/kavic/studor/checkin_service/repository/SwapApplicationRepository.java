package com.kavic.studor.checkin_service.repository;

import com.kavic.studor.checkin_service.entity.SwapApplication;
import com.kavic.studor.checkin_service.enums.ApplicationStatus;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 调换申请数据访问接口
 */
@Mapper
public interface SwapApplicationRepository {

    /**
     * 插入调换申请
     */
    @Insert("INSERT INTO swap_application (" +
            "student_id, current_bed_id, target_bed_id, swap_reason, " +
            "application_status, audit_user_id, audit_time, audit_remark, " +
            "create_time, update_time, deleted" +
            ") VALUES (" +
            "#{studentId}, " +
            "#{currentBedId}, " +
            "#{targetBedId}, " +
            "#{swapReason}, " +
            "#{applicationStatus, typeHandler=com.kavic.studor.checkin_service.handler.ApplicationStatusTypeHandler}, " +
            "#{auditUserId}, " +
            "#{auditTime}, " +
            "#{auditRemark}, " +
            "#{createTime}, " +
            "#{updateTime}, " +
            "#{deleted}" +
            ")")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SwapApplication application);

    /**
     * 根据ID查询调换申请
     */
    @Select("SELECT * FROM swap_application WHERE id = #{id} AND deleted = 0")
    @Results(id = "swapApplicationMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "studentId", column = "student_id"),
            @Result(property = "currentBedId", column = "current_bed_id"),
            @Result(property = "targetBedId", column = "target_bed_id"),
            @Result(property = "swapReason", column = "swap_reason"),
            @Result(property = "applicationStatus", column = "application_status", typeHandler = com.kavic.studor.checkin_service.handler.ApplicationStatusTypeHandler.class),
            @Result(property = "auditUserId", column = "audit_user_id"),
            @Result(property = "auditTime", column = "audit_time"),
            @Result(property = "auditRemark", column = "audit_remark"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time"),
            @Result(property = "deleted", column = "deleted")
    })
    SwapApplication selectById(@Param("id") Long id);

    /**
     * 根据学生ID查询调换申请列表
     */
    @Select("SELECT * FROM swap_application WHERE student_id = #{studentId} AND deleted = 0 ORDER BY create_time DESC")
    @ResultMap("swapApplicationMap")
    List<SwapApplication> selectByStudentId(@Param("studentId") Long studentId);

    /**
     * 根据状态查询调换申请列表
     */
    @Select("SELECT * FROM swap_application WHERE application_status = #{status, typeHandler=com.kavic.studor.checkin_service.handler.ApplicationStatusTypeHandler} AND deleted = 0 ORDER BY create_time DESC")
    @ResultMap("swapApplicationMap")
    List<SwapApplication> selectByStatus(@Param("status") ApplicationStatus status);

    /**
     * 更新调换申请
     */
    @Update("UPDATE swap_application SET " +
            "student_id = #{studentId}, " +
            "current_bed_id = #{currentBedId}, " +
            "target_bed_id = #{targetBedId}, " +
            "swap_reason = #{swapReason}, " +
            "application_status = #{applicationStatus, typeHandler=com.kavic.studor.checkin_service.handler.ApplicationStatusTypeHandler}, " +
            "audit_user_id = #{auditUserId}, " +
            "audit_time = #{auditTime}, " +
            "audit_remark = #{auditRemark}, " +
            "update_time = #{updateTime}, " +
            "deleted = #{deleted} " +
            "WHERE id = #{id}")
    int update(SwapApplication application);

    /**
     * 根据ID删除调换申请（逻辑删除）
     */
    @Update("UPDATE swap_application SET deleted = 1, update_time = NOW() WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 根据ID更新申请状态
     */
    @Update("UPDATE swap_application SET " +
            "application_status = #{status, typeHandler=com.kavic.studor.checkin_service.handler.ApplicationStatusTypeHandler}, " +
            "audit_user_id = #{auditUserId}, " +
            "audit_time = NOW(), " +
            "audit_remark = #{auditRemark}, " +
            "update_time = NOW() " +
            "WHERE id = #{id} AND deleted = 0")
    int updateStatus(@Param("id") Long id, 
                     @Param("status") ApplicationStatus status,
                     @Param("auditUserId") Long auditUserId,
                     @Param("auditRemark") String auditRemark);
}
