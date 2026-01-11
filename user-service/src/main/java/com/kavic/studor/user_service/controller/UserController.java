package com.kavic.studor.user_service.controller;

import com.kavic.studor.user_service.entity.SysUser;
import com.kavic.studor.user_service.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * 用户管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Value("${server.port}")
    private String serverPort;
    
    /**
     * 分页查询学生
     * GET /api/user/students
     */
    @GetMapping("/students")
    public Map<String, Object> getStudents(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size) {
        return userService.getStudents(page, size);
    }
    
    /**
     * 创建学生
     * POST /api/user/students
     */
    @PostMapping("/students")
    public Map<String, Object> createStudent(@RequestBody SysUser student) {
        // 验证必要字段
        if (student.getUsername() == null || student.getUsername().trim().isEmpty()) {
            return Map.of(
                "success", false,
                "message", "用户名不能为空"
            );
        }
        if (student.getPassword() == null || student.getPassword().trim().isEmpty()) {
            return Map.of(
                "success", false,
                "message", "密码不能为空"
            );
        }
        
        // 设置用户类型为学生
        student.setUser_type(1);
        
        try {
            boolean success = userService.createStudent(student);
            return Map.of(
                "success", success,
                "message", success ? "创建成功" : "创建失败",
                "data", student
            );
        } catch (RuntimeException e) {
            // 捕获用户名重复异常
            if (e.getMessage() != null && e.getMessage().contains("用户名已存在")) {
                return Map.of(
                    "success", false,
                    "message", "用户名已存在"
                );
            }
            // 其他异常
            return Map.of(
                "success", false,
                "message", "创建学生失败: " + e.getMessage()
            );
        }
    }
    
    /**
     * 分页查询宿管
     * GET /api/user/staffs
     */
    @GetMapping("/staffs")
    public Map<String, Object> getStaffs(
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size) {
        return userService.getStaffs(page, size);
    }
    
    /**
     * 创建宿管
     * POST /api/user/staffs
     */
    @PostMapping("/staffs")
    public Map<String, Object> createStaff(@RequestBody SysUser staff) {
        // 验证必要字段
        if (staff.getUsername() == null || staff.getUsername().trim().isEmpty()) {
            return Map.of(
                "success", false,
                "message", "用户名不能为空"
            );
        }
        if (staff.getPassword() == null || staff.getPassword().trim().isEmpty()) {
            return Map.of(
                "success", false,
                "message", "密码不能为空"
            );
        }
        
        // 设置用户类型为宿管
        staff.setUser_type(2);
        
        try {
            boolean success = userService.createStaff(staff);
            return Map.of(
                "success", success,
                "message", success ? "创建成功" : "创建失败",
                "data", staff
            );
        } catch (RuntimeException e) {
            // 捕获用户名重复异常
            if (e.getMessage() != null && e.getMessage().contains("用户名已存在")) {
                return Map.of(
                    "success", false,
                    "message", "用户名已存在"
                );
            }
            // 其他异常
            return Map.of(
                "success", false,
                "message", "创建宿管失败: " + e.getMessage()
            );
        }
    }
    
    /**
     * 修改用户状态
     * PUT /api/user/{id}/status
     */
    @PutMapping("/{id}/status")
    public Map<String, Object> updateUserStatus(
            @PathVariable("id") Long id,
            @RequestBody Map<String, Integer> statusRequest) {
        Integer status = statusRequest.get("status");
        
        if (status == null || (status != 0 && status != 1)) {
            return Map.of(
                "success", false,
                "message", "状态值必须为0或1"
            );
        }
        
        boolean success = userService.updateUserStatus(id, status);
        return Map.of(
            "success", success,
            "message", success ? "更新成功" : "更新失败"
        );
    }
    
    /**
     * 根据ID查询用户
     * GET /api/user/{id}
     */
    @GetMapping("/{id}")
    public Map<String, Object> getUserById(@PathVariable("id") Long id) {
        log.info("用户服务请求处理 - 实例端口: {}, 用户ID: {}", serverPort, id);
        SysUser user = userService.getUserById(id);
        if (user == null) {
            log.warn("用户不存在 - 实例端口: {}, 用户ID: {}", serverPort, id);
            return Map.of(
                "success", false,
                "message", "用户不存在"
            );
        }
        log.info("用户查询成功 - 实例端口: {}, 用户ID: {}", serverPort, id);
        return Map.of(
            "success", true,
            "data", user
        );
    }
    
    /**
     * 创建用户
     * POST /api/user
     */
    @PostMapping
    public Map<String, Object> createUser(@RequestBody SysUser user) {
        // 验证必要字段
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return Map.of(
                "success", false,
                "message", "用户名不能为空"
            );
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return Map.of(
                "success", false,
                "message", "密码不能为空"
            );
        }
        if (user.getUser_type() == null) {
            return Map.of(
                "success", false,
                "message", "用户类型不能为空"
            );
        }
        
        try {
            boolean success = userService.createUser(user);
            return Map.of(
                "success", success,
                "message", success ? "创建成功" : "创建失败",
                "data", user
            );
        } catch (RuntimeException e) {
            // 捕获用户名重复异常
            if (e.getMessage() != null && e.getMessage().contains("用户名已存在")) {
                return Map.of(
                    "success", false,
                    "message", "用户名已存在"
                );
            }
            // 其他异常
            return Map.of(
                "success", false,
                "message", "创建用户失败: " + e.getMessage()
            );
        }
    }
    
    /**
     * 更新用户
     * PUT /api/user/{id}
     */
    @PutMapping("/{id}")
    public Map<String, Object> updateUser(
            @PathVariable("id") Long id,
            @RequestBody SysUser user) {
        user.setId(id);
        
        // 验证必要字段
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return Map.of(
                "success", false,
                "message", "用户名不能为空"
            );
        }
        
        boolean success = userService.updateUser(user);
        return Map.of(
            "success", success,
            "message", success ? "更新成功" : "更新失败"
        );
    }
    
    /**
     * 删除用户
     * DELETE /api/user/{id}
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteUser(@PathVariable("id") Long id) {
        boolean success = userService.deleteUser(id);
        return Map.of(
            "success", success,
            "message", success ? "删除成功" : "删除失败"
        );
    }
}
