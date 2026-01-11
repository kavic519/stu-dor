package com.kavic.studor.user_service.mapper;

import com.kavic.studor.user_service.entity.SysUserRole;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 用户角色关系表Mapper接口
 */
@Mapper
public interface SysUserRoleMapper {
    
    /**
     * 根据用户ID查询用户角色关系
     */
    @Select("SELECT id, user_id, role_id, create_time " +
            "FROM sys_user_role WHERE user_id = #{userId}")
    List<SysUserRole> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据角色ID查询用户角色关系
     */
    @Select("SELECT id, user_id, role_id, create_time " +
            "FROM sys_user_role WHERE role_id = #{roleId}")
    List<SysUserRole> selectByRoleId(@Param("roleId") Long roleId);
    
    /**
     * 插入用户角色关系
     */
    @Insert("INSERT INTO sys_user_role (user_id, role_id, create_time) " +
            "VALUES (#{userId}, #{roleId}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysUserRole userRole);
    
    /**
     * 删除用户角色关系
     */
    @Delete("DELETE FROM sys_user_role WHERE user_id = #{userId} AND role_id = #{roleId}")
    int deleteByUserIdAndRoleId(@Param("userId") Long userId, @Param("roleId") Long roleId);
    
    /**
     * 根据用户ID删除所有角色关系
     */
    @Delete("DELETE FROM sys_user_role WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
    
    /**
     * 根据角色ID删除所有用户关系
     */
    @Delete("DELETE FROM sys_user_role WHERE role_id = #{roleId}")
    int deleteByRoleId(@Param("roleId") Long roleId);
}
