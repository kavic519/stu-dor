package com.kavic.studor.user_service.mapper;

import com.kavic.studor.user_service.entity.SysUser;
import org.apache.ibatis.annotations.*;
import java.util.List;

/**
 * 用户表Mapper接口
 */
@Mapper
public interface SysUserMapper {
    
    /**
     * 根据ID查询用户
     */
    @Select("SELECT id, username, password, real_name, email, phone, user_type, status, " +
            "last_login_time, create_time, update_time, deleted " +
            "FROM sys_user WHERE id = #{id} AND deleted = 0")
    SysUser selectById(@Param("id") Long id);
    
    /**
     * 根据用户名查询用户
     */
    @Select("SELECT id, username, password, real_name, email, phone, user_type, status, " +
            "last_login_time, create_time, update_time, deleted " +
            "FROM sys_user WHERE username = #{username} AND deleted = 0")
    SysUser selectByUsername(@Param("username") String username);
    
    /**
     * 查询所有用户
     */
    @Select("SELECT id, username, password, real_name, email, phone, user_type, status, " +
            "last_login_time, create_time, update_time, deleted " +
            "FROM sys_user WHERE deleted = 0")
    List<SysUser> selectAll();
    
    /**
     * 分页查询用户
     */
    @Select("SELECT id, username, password, real_name, email, phone, user_type, status, " +
            "last_login_time, create_time, update_time, deleted " +
            "FROM sys_user WHERE deleted = 0 ORDER BY id DESC LIMIT #{offset}, #{limit}")
    List<SysUser> selectPage(@Param("offset") Integer offset, @Param("limit") Integer limit);
    
    /**
     * 根据用户类型分页查询
     */
    @Select("SELECT id, username, password, real_name, email, phone, user_type, status, " +
            "last_login_time, create_time, update_time, deleted " +
            "FROM sys_user WHERE deleted = 0 AND user_type = #{userType} " +
            "ORDER BY id DESC LIMIT #{offset}, #{limit}")
    List<SysUser> selectByUserTypePage(@Param("userType") Integer userType, 
                                      @Param("offset") Integer offset, 
                                      @Param("limit") Integer limit);
    
    /**
     * 统计用户数量
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE deleted = 0")
    Long count();
    
    /**
     * 根据用户类型统计数量
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE deleted = 0 AND user_type = #{userType}")
    Long countByUserType(@Param("userType") Integer userType);
    
    /**
     * 插入用户
     */
    @Insert("INSERT INTO sys_user (username, password, real_name, email, phone, " +
            "user_type, status, last_login_time, create_time, update_time, deleted) " +
            "VALUES (#{username}, #{password}, #{realName}, #{email}, #{phone}, " +
            "#{userType}, #{status}, #{lastLoginTime}, NOW(), NOW(), 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SysUser user);
    
    /**
     * 更新用户
     */
    @Update("<script>" +
            "UPDATE sys_user " +
            "<set>" +
            "<if test='username != null'>username = #{username},</if>" +
            "<if test='password != null'>password = #{password},</if>" +
            "<if test='realName != null'>real_name = #{realName},</if>" +
            "<if test='email != null'>email = #{email},</if>" +
            "<if test='phone != null'>phone = #{phone},</if>" +
            "<if test='userType != null'>user_type = #{userType},</if>" +
            "<if test='status != null'>status = #{status},</if>" +
            "<if test='lastLoginTime != null'>last_login_time = #{lastLoginTime},</if>" +
            "update_time = NOW()" +
            "</set>" +
            "WHERE id = #{id} AND deleted = 0" +
            "</script>")
    int update(SysUser user);
    
    /**
     * 更新用户状态
     */
    @Update("UPDATE sys_user SET status = #{status}, update_time = NOW() " +
            "WHERE id = #{id} AND deleted = 0")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    /**
     * 删除用户（逻辑删除）
     */
    @Update("UPDATE sys_user SET deleted = 1, update_time = NOW() WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
    
}
