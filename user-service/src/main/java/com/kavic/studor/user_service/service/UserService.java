package com.kavic.studor.user_service.service;

import com.kavic.studor.user_service.entity.SysUser;
import java.util.List;
import java.util.Map;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 用户登录
     */
    Map<String, Object> login(String username, String password);
    
    /**
     * 刷新token
     */
    Map<String, Object> refreshToken(String refreshToken);
    
    /**
     * 根据ID查询用户
     */
    SysUser getUserById(Long id);
    
    /**
     * 根据用户名查询用户
     */
    SysUser getUserByUsername(String username);
    
    /**
     * 分页查询学生
     */
    Map<String, Object> getStudents(Integer page, Integer size);
    
    /**
     * 创建学生
     */
    boolean createStudent(SysUser student);
    
    /**
     * 分页查询宿管
     */
    Map<String, Object> getStaffs(Integer page, Integer size);
    
    /**
     * 创建宿管
     */
    boolean createStaff(SysUser staff);
    
    /**
     * 修改用户状态
     */
    boolean updateUserStatus(Long id, Integer status);
    
    /**
     * 创建用户
     */
    boolean createUser(SysUser user);
    
    /**
     * 更新用户
     */
    boolean updateUser(SysUser user);
    
    /**
     * 删除用户
     */
    boolean deleteUser(Long id);
}
