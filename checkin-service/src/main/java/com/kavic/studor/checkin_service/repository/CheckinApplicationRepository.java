package com.kavic.studor.checkin_service.repository;

import com.kavic.studor.checkin_service.entity.CheckinApplication;
import com.kavic.studor.checkin_service.enums.ApplicationStatus;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 入住申请数据访问接口
 */
@Mapper
public interface CheckinApplicationRepository {

    /**
     * 插入入住申请
     */
    @Insert("INSERT INTO checkin_application (" +
            "student_id, application_type, preferred_building_type, preferred_room_type, " +
            "reason, application_status, audit_user_id, audit_time, audit_remark, " +
            "create_time, update_time, deleted" +
            ") VALUES (" +
            "#{studentId}, " +
            "#{applicationType, typeHandler=com.kavic.studor.checkin_service.handler.ApplicationTypeHandler}, " +
            "#{preferredBuildingType, typeHandler=com.kavic.studor.checkin_service.handler.BuildingTypeHandler}, " +
            "#{preferredRoomType, typeHandler=com.kavic.studor.checkin_service.handler.RoomTypeHandler}, " +
            "#{reason}, " +
            "#{applicationStatus, typeHandler=com.kavic.studor.checkin_service.handler.ApplicationStatusHandler}, " +
            "#{auditUserId}, " +
            "#{auditTime}, " +
            "#{auditRemark}, " +
            "#{createTime}, " +
            "#{updateTime}, " +
            "#{deleted}" +
            ")")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CheckinApplication application);

    /**
     * 根据ID查询入住申请
     */
    @Select("SELECT * FROM checkin_application WHERE id = #{id} AND deleted = 0")
    @Results(id = "checkinApplicationMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "studentId", column = "student_id"),
            @Result(property = "applicationType", column = "application_type", typeHandler = com.kavic.studor.checkin_service.handler.ApplicationTypeHandler.class),
            @Result(property = "preferredBuildingType", column = "preferred_building_type", typeHandler = com.kavic.studor.checkin_service.handler.BuildingTypeHandler.class),
            @Result(property = "preferredRoomType", column = "preferred_room_type", typeHandler = com.kavic.studor.checkin_service.handler.RoomTypeHandler.class),
            @Result(property = "reason", column = "reason"),
            @Result(property = "applicationStatus", column = "application_status", typeHandler = com.kavic.studor.checkin_service.handler.ApplicationStatusHandler.class),
            @Result(property = "auditUserId", column = "audit_user_id"),
            @Result(property = "auditTime", column = "audit_time"),
            @Result(property = "auditRemark", column = "audit_remark"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time"),
            @Result(property = "deleted", column = "deleted")
    })
    CheckinApplication selectById(@Param("id") Long id);

    /**
     * 根据学生ID查询入住申请列表
     */
    @Select("SELECT * FROM checkin_application WHERE student_id = #{studentId} AND deleted = 0 ORDER BY create_time DESC")
    @ResultMap("checkinApplicationMap")
    List<CheckinApplication> selectByStudentId(@Param("studentId") Long studentId);

    /**
     * 根据状态查询入住申请列表
     */
    @Select("SELECT * FROM checkin_application WHERE application_status = #{status, typeHandler=com.kavic.studor.checkin_service.handler.ApplicationStatusHandler} AND deleted = 0 ORDER BY create_time DESC")
    @ResultMap("checkinApplicationMap")
    List<CheckinApplication> selectByStatus(@Param("status") ApplicationStatus status);

    /**
     * 更新入住申请
     */
    @Update("UPDATE checkin_application SET " +
            "student_id = #{studentId}, " +
            "application_type = #{applicationType, typeHandler=com.kavic.studor.checkin_service.handler.ApplicationTypeHandler}, " +
            "preferred_building_type = #{preferredBuildingType, typeHandler=com.kavic.studor.checkin_service.handler.BuildingTypeHandler}, " +
            "preferred_room_type = #{preferredRoomType, typeHandler=com.kavic.studor.checkin_service.handler.RoomTypeHandler}, " +
            "reason = #{reason}, " +
            "application_status = #{applicationStatus, typeHandler=com.kavic.studor.checkin_service.handler.ApplicationStatusHandler}, " +
            "audit_user_id = #{auditUserId}, " +
            "audit_time = #{auditTime}, " +
            "audit_remark = #{auditRemark}, " +
            "update_time = #{updateTime}, " +
            "deleted = #{deleted} " +
            "WHERE id = #{id}")
    int update(CheckinApplication application);

    /**
     * 根据ID删除入住申请（逻辑删除）
     */
    @Update("UPDATE checkin_application SET deleted = 1, update_time = NOW() WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 根据ID更新申请状态
     */
    @Update("UPDATE checkin_application SET " +
            "application_status = #{status, typeHandler=com.kavic.studor.checkin_service.handler.ApplicationStatusHandler}, " +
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
