package com.kavic.studor.dorm_service.mapper;

import com.kavic.studor.dorm_service.entity.Building;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 楼宇数据访问接口
 */
@Mapper
public interface BuildingMapper {
    
    /**
     * 插入楼宇
     */
    @Insert("INSERT INTO building(building_code, building_name, building_type, total_floors, total_rooms, description, status) " +
            "VALUES(#{building_code}, #{building_name}, #{building_type}, #{total_floors}, #{total_rooms}, #{description}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Building building);
    
    /**
     * 根据ID更新楼宇
     */
    @Update("UPDATE building SET building_code=#{building_code}, building_name=#{building_name}, building_type=#{building_type}, " +
            "total_floors=#{total_floors}, total_rooms=#{total_rooms}, description=#{description}, status=#{status} " +
            "WHERE id=#{id} AND deleted=0")
    int updateById(Building building);
    
    /**
     * 根据ID删除楼宇（逻辑删除）
     */
    @Update("UPDATE building SET deleted=1 WHERE id=#{id}")
    int deleteById(Long id);
    
    /**
     * 根据ID查询楼宇
     */
    @Select("SELECT * FROM building WHERE id=#{id} AND deleted=0")
    Building selectById(Long id);
    
    /**
     * 根据楼宇编号查询楼宇
     */
    @Select("SELECT * FROM building WHERE building_code=#{buildingCode} AND deleted=0")
    Building selectByBuildingCode(String buildingCode);
    
    /**
     * 分页查询楼宇列表
     */
    @Select("<script>" +
            "SELECT * FROM building WHERE deleted=0 " +
            "<if test='buildingCode != null and buildingCode != \"\"'> AND building_code LIKE CONCAT('%', #{buildingCode}, '%')</if>" +
            "<if test='buildingName != null and buildingName != \"\"'> AND building_name LIKE CONCAT('%', #{buildingName}, '%')</if>" +
            "<if test='buildingType != null'> AND building_type = #{buildingType}</if>" +
            "<if test='status != null'> AND status = #{status}</if>" +
            " ORDER BY create_time DESC" +
            "</script>")
    List<Building> selectPage(String buildingCode, String buildingName, Integer buildingType, Integer status);
    
    /**
     * 统计楼宇数量
     */
    @Select("SELECT COUNT(*) FROM building WHERE deleted=0")
    int countAll();
    
    /**
     * 查询所有启用的楼宇
     */
    @Select("SELECT * FROM building WHERE status=1 AND deleted=0 ORDER BY building_code")
    List<Building> selectAllEnabled();
}
