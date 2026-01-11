package com.kavic.studor.user_service.service;

import com.kavic.studor.user_service.entity.SysUser;
import com.kavic.studor.user_service.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 自定义UserDetailsService实现
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 查询用户信息
        SysUser sysUser = sysUserMapper.selectByUsername(username);
        if (sysUser == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        // 检查用户状态
        if (sysUser.getStatus() != 1) {
            throw new UsernameNotFoundException("用户已被禁用: " + username);
        }

        // 构建权限列表
        List<GrantedAuthority> authorities = new ArrayList<>();
        
        // 根据用户类型添加权限
        if (sysUser.getUser_type() != null) {
            switch (sysUser.getUser_type()) {
                case 1: // 学生
                    authorities.add(new SimpleGrantedAuthority("ROLE_STUDENT"));
                    break;
                case 2: // 宿管
                    authorities.add(new SimpleGrantedAuthority("ROLE_STAFF"));
                    break;
                case 3: // 管理员
                    authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
                    break;
            }
        }

        // 返回UserDetails对象
        return new User(
                sysUser.getUsername(),
                sysUser.getPassword(),
                authorities
        );
    }
}
