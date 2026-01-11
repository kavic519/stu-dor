package com.kavic.studor.user_service.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户表实体类
 */
@Data
public class SysUser {
    /**
     * 用户ID
     */
    private Long id;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 密码
     */
    private String password;
    
    /**
     * 真实姓名
     */
    private String real_name;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 用户类型：1-学生，2-宿管，3-管理员
     */
    private Integer user_type;
    
    /**
     * 状态：0-禁用，1-正常
     */
    private Integer status;
    
    /**
     * 最后登录时间
     */
    private LocalDateTime last_login_time;
    
    /**
     * 创建时间
     */
    private LocalDateTime create_time;
    
    /**
     * 更新时间
     */
    private LocalDateTime update_time;
    
    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    private Integer deleted;
    
    /**
     * 获取真实姓名（驼峰命名法兼容）
     */
    public String getRealName() {
        return real_name;
    }
    
    /**
     * 设置真实姓名（驼峰命名法兼容）
     */
    public void setRealName(String realName) {
        this.real_name = realName;
    }
    
    /**
     * 获取用户类型（驼峰命名法兼容）
     */
    public Integer getUserType() {
        return user_type;
    }
    
    /**
     * 设置用户类型（驼峰命名法兼容）
     */
    public void setUserType(Integer userType) {
        this.user_type = userType;
    }
    
    /**
     * 获取最后登录时间（驼峰命名法兼容）
     */
    public LocalDateTime getLastLoginTime() {
        return last_login_time;
    }
    
    /**
     * 设置最后登录时间（驼峰命名法兼容）
     */
    public void setLastLoginTime(LocalDateTime lastLoginTime) {
        this.last_login_time = lastLoginTime;
    }
    
    /**
     * 获取创建时间（驼峰命名法兼容）
     */
    public LocalDateTime getCreateTime() {
        return create_time;
    }
    
    /**
     * 设置创建时间（驼峰命名法兼容）
     */
    public void setCreateTime(LocalDateTime createTime) {
        this.create_time = createTime;
    }
    
    /**
     * 获取更新时间（驼峰命名法兼容）
     */
    public LocalDateTime getUpdateTime() {
        return update_time;
    }
    
    /**
     * 设置更新时间（驼峰命名法兼容）
     */
    public void setUpdateTime(LocalDateTime updateTime) {
        this.update_time = updateTime;
    }
}
