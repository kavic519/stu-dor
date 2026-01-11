package com.kavic.studor.dorm_service.mapper;

import com.kavic.studor.dorm_service.entity.Bed;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 床位数据访问接口
 */
@Mapper
public interface BedMapper {
    
    /**
     * 插入床位
     */
    @Insert("INSERT INTO bed(dormitory_id, bed_number, bed_status, student_id, description) " +
            "VALUES(#{dormitoryId}, #{bedNumber}, #{bedStatus}, #{studentId}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Bed bed);
    
    /**
     * 根据ID更新床位
     */
    @Update("UPDATE bed SET dormitory_id=#{dormitoryId}, bed_number=#{bedNumber}, " +
            "bed_status=#{bedStatus}, student_id=#{studentId}, description=#{description} " +
            "WHERE id=#{id} AND deleted=0")
    int updateById(Bed bed);
    
    /**
     * 根据ID删除床位（逻辑删除）
     */
    @Update("UPDATE bed SET deleted=1 WHERE id=#{id}")
    int deleteById(Long id);
    
    /**
     * 根据ID查询床位
     */
    @Select("SELECT * FROM bed WHERE id=#{id} AND deleted=0")
    Bed selectById(Long id);
    
    /**
     * 根据宿舍ID和床位号查询床位
     */
    @Select("SELECT * FROM bed WHERE dormitory_id=#{dormitoryId} AND bed_number=#{bedNumber} AND deleted=0")
    Bed selectByDormitoryIdAndBedNumber(Long dormitoryId, String bedNumber);
    
    /**
     * 根据宿舍ID查询床位列表
     */
    @Select("SELECT * FROM bed WHERE dormitory_id=#{dormitoryId} AND deleted=0 ORDER BY bed_number")
    List<Bed> selectByDormitoryId(Long dormitoryId);
    
    /**
     * 根据学生ID查询床位
     */
    @Select("SELECT * FROM bed WHERE student_id=#{studentId} AND deleted=0")
    Bed selectByStudentId(Long studentId);
    
    /**
     * 查询可用床位
     */
    @Select("<script>" +
            "SELECT b.* FROM bed b " +
            "INNER JOIN dormitory d ON b.dormitory_id = d.id AND d.deleted=0 AND d.room_status=1 " +
            "WHERE b.bed_status=0 AND b.deleted=0 " +
            "<if test='buildingId != null'> AND d.building_id = #{buildingId}</if>" +
            "<if test='dormitoryId != null'> AND b.dormitory_id = #{dormitoryId}</if>" +
            " ORDER BY d.building_id, d.room_number, b.bed_number" +
            "</script>")
    List<Bed> selectAvailableBeds(Long buildingId, Long dormitoryId);
    
    /**
     * 更新床位状态
     */
    @Update("UPDATE bed SET bed_status=#{bedStatus}, student_id=#{studentId} WHERE id=#{id}")
    int updateBedStatus(Long id, Integer bedStatus, Long studentId);
    
    /**
     * 根据宿舍ID统计床位数量
     */
    @Select("SELECT COUNT(*) FROM bed WHERE dormitory_id=#{dormitoryId} AND deleted=0")
    int countByDormitoryId(Long dormitoryId);
    
    /**
     * 根据宿舍ID和状态统计床位数量
     */
    @Select("SELECT COUNT(*) FROM bed WHERE dormitory_id=#{dormitoryId} AND bed_status=#{bedStatus} AND deleted=0")
    int countByDormitoryIdAndStatus(Long dormitoryId, Integer bedStatus);
    
    /**
     * 分页查询床位列表
     */
    @Select("<script>" +
            "SELECT b.* FROM bed b " +
            "INNER JOIN dormitory d ON b.dormitory_id = d.id AND d.deleted=0 " +
            "WHERE b.deleted=0 " +
            "<if test='dormitoryId != null'> AND b.dormitory_id = #{dormitoryId}</if>" +
            "<if test='bedStatus != null'> AND b.bed_status = #{bedStatus}</if>" +
            "<if test='studentId != null'> AND b.student_id = #{studentId}</if>" +
            " ORDER BY b.create_time DESC" +
            "</script>")
    List<Bed> selectPage(Long dormitoryId, Integer bedStatus, Long studentId);
}
