package com.kavic.studor.user_service.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户角色关系表实体类
 */
@Data
public class SysUserRole {
    /**
     * 关系ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 角色ID
     */
    private Long roleId;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
