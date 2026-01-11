package com.kavic.studor.user_service.service.impl;

import com.kavic.studor.user_service.entity.SysUser;
import com.kavic.studor.user_service.entity.SysUserRole;
import com.kavic.studor.user_service.mapper.SysUserMapper;
import com.kavic.studor.user_service.mapper.SysUserRoleMapper;
import com.kavic.studor.user_service.service.UserService;
import com.kavic.studor.user_service.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private SysUserMapper sysUserMapper;
    
    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Override
    public Map<String, Object> login(String username, String password) {
        Map<String, Object> result = new HashMap<>();
        
        // 查询用户
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户名或密码错误");
            return result;
        }
        
        // 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            result.put("success", false);
            result.put("message", "用户名或密码错误");
            return result;
        }
        
        // 检查用户状态
        if (user.getStatus() == 0) {
            result.put("success", false);
            result.put("message", "用户已被禁用");
            return result;
        }
        
        // 更新最后登录时间
        user.setLast_login_time(LocalDateTime.now());
        sysUserMapper.update(user);
        
        // 生成token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getUser_type());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername(), user.getUser_type());
        
        // 隐藏密码
        user.setPassword(null);
        
        result.put("success", true);
        result.put("token", token);
        result.put("refreshToken", refreshToken);
        result.put("user", user);
        
        return result;
    }
    
    @Override
    public Map<String, Object> refreshToken(String refreshToken) {
        Map<String, Object> result = new HashMap<>();
        
        // 验证refresh token
        if (!jwtUtil.validateToken(refreshToken) || !jwtUtil.isRefreshToken(refreshToken)) {
            result.put("success", false);
            result.put("message", "无效的refresh token");
            return result;
        }
        
        try {
            // 从refresh token中获取用户信息
            Long userId = jwtUtil.getUserIdFromToken(refreshToken);
            String username = jwtUtil.getUsernameFromToken(refreshToken);
            Integer userType = jwtUtil.getUserTypeFromToken(refreshToken);
            
            // 生成新的token
            String newToken = jwtUtil.generateToken(userId, username, userType);
            String newRefreshToken = jwtUtil.generateRefreshToken(userId, username, userType);
            
            result.put("success", true);
            result.put("token", newToken);
            result.put("refreshToken", newRefreshToken);
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "token解析失败");
        }
        
        return result;
    }
    
    @Override
    public SysUser getUserById(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        log.info("用户信息: {}", user);
        if (user != null) {
            log.info("从数据库获取的用户信息: ID={}, username={}, userType={}, status={}, email={}, phone={}", 
                user.getId(), user.getUsername(), user.getUser_type(), user.getStatus(), user.getEmail(), user.getPhone());
            
            // 如果userType为null，根据用户名设置默认值
            if (user.getUser_type() == null) {
                log.warn("用户ID={}的userType为null，尝试设置默认值", id);
                log.warn("用户详细信息: username={}, email={}, phone={}", 
                    user.getUsername(), user.getEmail(), user.getPhone());
                
                if ("admin".equals(user.getUsername())) {
                    user.setUser_type(3); // 管理员
                } else if (user.getUsername() != null && user.getUsername().startsWith("student")) {
                    user.setUser_type(1); // 学生
                } else {
                    user.setUser_type(1); // 默认设为学生
                }
                log.info("设置用户ID={}的userType为: {}", id, user.getUser_type());
            }
            
            // 如果status为null，设置默认值
            if (user.getStatus() == null) {
                log.warn("用户ID={}的status为null，设置为默认值1", id);
                user.setStatus(1); // 正常状态
            }
        } else {
            log.warn("未找到用户ID: {}", id);
        }
        return user;
    }
    
    @Override
    public SysUser getUserByUsername(String username) {
        return sysUserMapper.selectByUsername(username);
    }
    
    @Override
    public Map<String, Object> getStudents(Integer page, Integer size) {
        return getUserByType(1, page, size); // 1-学生
    }
    
    @Override
    @Transactional
    public boolean createStudent(SysUser student) {
        // 检查用户名是否已存在
        SysUser existingUser = sysUserMapper.selectByUsername(student.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        student.setUser_type(1); // 学生
        student.setStatus(1); // 正常
        student.setCreate_time(LocalDateTime.now());
        student.setUpdate_time(LocalDateTime.now());
        student.setDeleted(0);
        
        // 密码加密
        if (student.getPassword() == null || student.getPassword().isEmpty()) {
            student.setPassword("123456"); // 默认密码
        }
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        
        // 插入用户
        int result = sysUserMapper.insert(student);
        if (result <= 0) {
            return false;
        }
        
        // 为学生分配角色
        assignRoleToUser(student);
        
        return true;
    }
    
    @Override
    public Map<String, Object> getStaffs(Integer page, Integer size) {
        return getUserByType(2, page, size); // 2-宿管
    }
    
    @Override
    @Transactional
    public boolean createStaff(SysUser staff) {
        // 检查用户名是否已存在
        SysUser existingUser = sysUserMapper.selectByUsername(staff.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        staff.setUser_type(2); // 宿管
        staff.setStatus(1); // 正常
        staff.setCreate_time(LocalDateTime.now());
        staff.setUpdate_time(LocalDateTime.now());
        staff.setDeleted(0);
        
        // 密码加密
        if (staff.getPassword() == null || staff.getPassword().isEmpty()) {
            staff.setPassword("123456"); // 默认密码
        }
        staff.setPassword(passwordEncoder.encode(staff.getPassword()));
        
        // 插入用户
        int result = sysUserMapper.insert(staff);
        if (result <= 0) {
            return false;
        }
        
        // 为宿管分配角色
        assignRoleToUser(staff);
        
        return true;
    }
    
    @Override
    public boolean updateUserStatus(Long id, Integer status) {
        return sysUserMapper.updateStatus(id, status) > 0;
    }
    
    @Override
    @Transactional
    public boolean createUser(SysUser user) {
        // 检查用户名是否已存在
        SysUser existingUser = sysUserMapper.selectByUsername(user.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        user.setCreate_time(LocalDateTime.now());
        user.setUpdate_time(LocalDateTime.now());
        user.setDeleted(0);
        
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        
        // 密码加密
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        
        // 插入用户
        int result = sysUserMapper.insert(user);
        if (result <= 0) {
            return false;
        }
        
        // 为用户分配角色
        assignRoleToUser(user);
        
        return true;
    }
    
    @Override
    @Transactional
    public boolean updateUser(SysUser user) {
        user.setUpdate_time(LocalDateTime.now());
        
        // 如果密码不为空，则加密
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        
        return sysUserMapper.update(user) > 0;
    }
    
    @Override
    @Transactional
    public boolean deleteUser(Long id) {
        return sysUserMapper.deleteById(id) > 0;
    }
    
    /**
     * 根据用户类型分页查询用户
     */
    private Map<String, Object> getUserByType(Integer userType, Integer page, Integer size) {
        Map<String, Object> result = new HashMap<>();
        
        // 参数校验
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        
        // 计算偏移量
        int offset = (page - 1) * size;
        
        // 查询数据
        List<SysUser> users = sysUserMapper.selectByUserTypePage(userType, offset, size);
        Long total = sysUserMapper.countByUserType(userType);
        
        // 计算总页数
        Long totalPages = (total + size - 1) / size;
        
        // 隐藏密码
        for (SysUser user : users) {
            user.setPassword(null);
        }
        
        result.put("success", true);
        result.put("data", users);
        result.put("page", page);
        result.put("size", size);
        result.put("total", total);
        result.put("totalPages", totalPages);
        
        return result;
    }
    
    /**
     * 为用户分配角色
     * 根据用户类型分配对应的角色
     */
    private void assignRoleToUser(SysUser user) {
        Long roleId = null;
        
        // 根据用户类型确定角色ID
        switch (user.getUser_type()) {
            case 1: // 学生
                roleId = 2L; // student角色ID为2
                break;
            case 2: // 宿管
                roleId = 3L; // staff角色ID为3
                break;
            case 3: // 管理员
                roleId = 1L; // admin角色ID为1
                break;
            default:
                // 默认分配学生角色
                roleId = 2L;
                break;
        }
        
        // 创建用户角色关系
        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(roleId);
        userRole.setCreateTime(LocalDateTime.now());
        
        sysUserRoleMapper.insert(userRole);
    }
}
