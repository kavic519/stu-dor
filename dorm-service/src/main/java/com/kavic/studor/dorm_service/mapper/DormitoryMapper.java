package com.kavic.studor.dorm_service.mapper;

import com.kavic.studor.dorm_service.entity.Dormitory;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 宿舍数据访问接口
 */
@Mapper
public interface DormitoryMapper {
    
    /**
     * 插入宿舍
     */
    @Insert("INSERT INTO dormitory(building_id, room_number, floor, room_type, total_beds, occupied_beds, room_status, description) " +
            "VALUES(#{buildingId}, #{roomNumber}, #{floor}, #{roomType}, #{totalBeds}, #{occupiedBeds}, #{roomStatus}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Dormitory dormitory);
    
    /**
     * 根据ID更新宿舍
     */
    @Update("UPDATE dormitory SET building_id=#{buildingId}, room_number=#{roomNumber}, floor=#{floor}, " +
            "room_type=#{roomType}, total_beds=#{totalBeds}, occupied_beds=#{occupiedBeds}, " +
            "room_status=#{roomStatus}, description=#{description} " +
            "WHERE id=#{id} AND deleted=0")
    int updateById(Dormitory dormitory);
    
    /**
     * 根据ID删除宿舍（逻辑删除）
     */
    @Update("UPDATE dormitory SET deleted=1 WHERE id=#{id}")
    int deleteById(Long id);
    
    /**
     * 根据ID查询宿舍
     */
    @Select("SELECT * FROM dormitory WHERE id=#{id} AND deleted=0")
    Dormitory selectById(Long id);
    
    /**
     * 根据楼宇ID和房间号查询宿舍
     */
    @Select("SELECT * FROM dormitory WHERE building_id=#{buildingId} AND room_number=#{roomNumber} AND deleted=0")
    Dormitory selectByBuildingIdAndRoomNumber(Long buildingId, String roomNumber);
    
    /**
     * 分页查询宿舍列表
     */
    @Select("<script>" +
            "SELECT d.* FROM dormitory d WHERE d.deleted=0 " +
            "<if test='buildingId != null'> AND d.building_id = #{buildingId}</if>" +
            "<if test='roomNumber != null and roomNumber != \"\"'> AND d.room_number LIKE CONCAT('%', #{roomNumber}, '%')</if>" +
            "<if test='floor != null'> AND d.floor = #{floor}</if>" +
            "<if test='roomType != null'> AND d.room_type = #{roomType}</if>" +
            "<if test='roomStatus != null'> AND d.room_status = #{roomStatus}</if>" +
            " ORDER BY d.create_time DESC" +
            "</script>")
    List<Dormitory> selectPage(Long buildingId, String roomNumber, Integer floor, Integer roomType, Integer roomStatus);
    
    /**
     * 根据楼宇ID查询宿舍列表
     */
    @Select("SELECT * FROM dormitory WHERE building_id=#{buildingId} AND deleted=0 ORDER BY floor, room_number")
    List<Dormitory> selectByBuildingId(Long buildingId);
    
    /**
     * 更新宿舍占用床位数
     */
    @Update("UPDATE dormitory SET occupied_beds=#{occupiedBeds} WHERE id=#{id}")
    int updateOccupiedBeds(Long id, Integer occupiedBeds);
    
    /**
     * 统计宿舍数量
     */
    @Select("SELECT COUNT(*) FROM dormitory WHERE deleted=0")
    int countAll();
    
    /**
     * 根据楼宇ID统计宿舍数量
     */
    @Select("SELECT COUNT(*) FROM dormitory WHERE building_id=#{buildingId} AND deleted=0")
    int countByBuildingId(Long buildingId);
}
