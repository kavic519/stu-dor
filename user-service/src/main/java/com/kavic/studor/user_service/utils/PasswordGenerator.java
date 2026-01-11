package com.kavic.studor.user_service.utils;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 生成admin123的哈希值
        String adminPassword = "admin123";
        String adminHash = encoder.encode(adminPassword);
        System.out.println("admin123: " + adminHash);
        
        // 生成student123的哈希值
        String studentPassword = "student123";
        String studentHash = encoder.encode(studentPassword);
        System.out.println("student123: " + studentHash);
        
        // 生成staff123的哈希值
        String staffPassword = "staff123";
        String staffHash = encoder.encode(staffPassword);
        System.out.println("staff123: " + staffHash);
        
        // 生成123456的哈希值
        String defaultPassword = "123456";
        String defaultHash = encoder.encode(defaultPassword);
        System.out.println("123456: " + defaultHash);
    }
}
