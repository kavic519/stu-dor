package com.kavic.studor.checkin_service.repository;

import com.kavic.studor.checkin_service.entity.AccommodationRecord;
import com.kavic.studor.checkin_service.enums.RecordStatus;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 住宿记录数据访问接口
 */
@Mapper
public interface AccommodationRecordRepository {

    /**
     * 插入住宿记录
     */
    @Insert("INSERT INTO accommodation_record (" +
            "student_id, bed_id, checkin_date, expected_checkout_date, actual_checkout_date, " +
            "record_status, remark, create_time, update_time, deleted" +
            ") VALUES (" +
            "#{studentId}, " +
            "#{bedId}, " +
            "#{checkinDate}, " +
            "#{expectedCheckoutDate}, " +
            "#{actualCheckoutDate}, " +
            "#{recordStatus, typeHandler=com.kavic.studor.checkin_service.handler.RecordStatusHandler}, " +
            "#{remark}, " +
            "#{createTime}, " +
            "#{updateTime}, " +
            "#{deleted}" +
            ")")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AccommodationRecord record);

    /**
     * 根据ID查询住宿记录
     */
    @Select("SELECT * FROM accommodation_record WHERE id = #{id} AND deleted = 0")
    @Results(id = "accommodationRecordMap", value = {
            @Result(property = "id", column = "id"),
            @Result(property = "studentId", column = "student_id"),
            @Result(property = "bedId", column = "bed_id"),
            @Result(property = "checkinDate", column = "checkin_date"),
            @Result(property = "expectedCheckoutDate", column = "expected_checkout_date"),
            @Result(property = "actualCheckoutDate", column = "actual_checkout_date"),
            @Result(property = "recordStatus", column = "record_status", typeHandler = com.kavic.studor.checkin_service.handler.RecordStatusHandler.class),
            @Result(property = "remark", column = "remark"),
            @Result(property = "createTime", column = "create_time"),
            @Result(property = "updateTime", column = "update_time"),
            @Result(property = "deleted", column = "deleted")
    })
    AccommodationRecord selectById(@Param("id") Long id);

    /**
     * 根据学生ID查询住宿记录列表
     */
    @Select("SELECT * FROM accommodation_record WHERE student_id = #{studentId} AND deleted = 0 ORDER BY checkin_date DESC")
    @ResultMap("accommodationRecordMap")
    List<AccommodationRecord> selectByStudentId(@Param("studentId") Long studentId);

    /**
     * 根据床位ID查询住宿记录
     */
    @Select("SELECT * FROM accommodation_record WHERE bed_id = #{bedId} AND deleted = 0 AND record_status = 1")
    @ResultMap("accommodationRecordMap")
    AccommodationRecord selectByBedId(@Param("bedId") Long bedId);

    /**
     * 根据状态查询住宿记录列表
     */
    @Select("SELECT * FROM accommodation_record WHERE record_status = #{status, typeHandler=com.kavic.studor.checkin_service.handler.RecordStatusHandler} AND deleted = 0 ORDER BY checkin_date DESC")
    @ResultMap("accommodationRecordMap")
    List<AccommodationRecord> selectByStatus(@Param("status") RecordStatus status);

    /**
     * 更新住宿记录
     */
    @Update("UPDATE accommodation_record SET " +
            "student_id = #{studentId}, " +
            "bed_id = #{bedId}, " +
            "checkin_date = #{checkinDate}, " +
            "expected_checkout_date = #{expectedCheckoutDate}, " +
            "actual_checkout_date = #{actualCheckoutDate}, " +
            "record_status = #{recordStatus, typeHandler=com.kavic.studor.checkin_service.handler.RecordStatusHandler}, " +
            "remark = #{remark}, " +
            "update_time = #{updateTime}, " +
            "deleted = #{deleted} " +
            "WHERE id = #{id}")
    int update(AccommodationRecord record);

    /**
     * 根据ID删除住宿记录（逻辑删除）
     */
    @Update("UPDATE accommodation_record SET deleted = 1, update_time = NOW() WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    /**
     * 根据学生ID和状态查询住宿记录
     */
    @Select("SELECT * FROM accommodation_record WHERE student_id = #{studentId} AND record_status = #{status, typeHandler=com.kavic.studor.checkin_service.handler.RecordStatusHandler} AND deleted = 0")
    @ResultMap("accommodationRecordMap")
    AccommodationRecord selectByStudentIdAndStatus(@Param("studentId") Long studentId, 
                                                   @Param("status") RecordStatus status);

    /**
     * 更新住宿记录状态
     */
    @Update("UPDATE accommodation_record SET " +
            "record_status = #{status, typeHandler=com.kavic.studor.checkin_service.handler.RecordStatusHandler}, " +
            "actual_checkout_date = #{actualCheckoutDate}, " +
            "update_time = NOW() " +
            "WHERE id = #{id} AND deleted = 0")
    int updateStatus(@Param("id") Long id, 
                     @Param("status") RecordStatus status,
                     @Param("actualCheckoutDate") String actualCheckoutDate);

    /**
     * 更新学生床位
     */
    @Update("UPDATE accommodation_record SET " +
            "bed_id = #{newBedId}, " +
            "update_time = NOW() " +
            "WHERE student_id = #{studentId} AND record_status = 1 AND deleted = 0")
    int updateBedForStudent(@Param("studentId") Long studentId, 
                           @Param("newBedId") Long newBedId);
}
