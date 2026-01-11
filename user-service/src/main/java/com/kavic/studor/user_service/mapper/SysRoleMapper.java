package com.kavic.studor.user_service.mapper;

import com.kavic.studor.user_service.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 角色表Mapper接口
 */
@Mapper
public interface SysRoleMapper {
    
    /**
     * 根据ID查询角色
     */
    SysRole selectById(@Param("id") Long id);
    
    /**
     * 根据角色编码查询角色
     */
    SysRole selectByRoleCode(@Param("roleCode") String roleCode);
    
    /**
     * 查询所有角色
     */
    List<SysRole> selectAll();
    
    /**
     * 插入角色
     */
    int insert(SysRole role);
    
    /**
     * 更新角色
     */
    int update(SysRole role);
    
    /**
     * 删除角色（逻辑删除）
     */
    int deleteById(@Param("id") Long id);
}
