-- 创建数据库
CREATE DATABASE IF NOT EXISTS user_db DEFAULT CHARACTER SET utf8 COLLATE utf8_general_ci;

USE user_db;

-- 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    user_type TINYINT NOT NULL DEFAULT 1 COMMENT '用户类型：1-学生，2-宿管，3-管理员',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_username (username),
    INDEX idx_user_type (user_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    description VARCHAR(255) COMMENT '角色描述',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='角色表';

-- 用户角色关系表
CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '关系ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id),
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id),
    FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户角色关系表';

-- 插入默认角色数据
INSERT INTO sys_role (role_code, role_name, description, status) VALUES
('admin', '管理员', '系统管理员，拥有所有权限', 1),
('student', '学生', '学生用户', 1),
('staff', '宿管', '宿舍管理员', 1)
ON DUPLICATE KEY UPDATE role_name = VALUES(role_name), description = VALUES(description);

-- 插入默认管理员用户（密码：admin123）
INSERT INTO sys_user (username, password, real_name, email, phone, user_type, status) VALUES
('admin', '$2a$10$1Yv86SIEpA53vw3/SfXWietrivw9eD4UTqnldNgFWjNjnfK6VqJMC', '系统管理员', 'admin@studor.com', '13800138000', 3, 1)
ON DUPLICATE KEY UPDATE real_name = VALUES(real_name), email = VALUES(email), phone = VALUES(phone);

-- 插入默认学生用户（密码：student123）
INSERT INTO sys_user (username, password, real_name, email, phone, user_type, status) VALUES
('student001', '$2a$10$E3DLV0A5haZ05bFBhr.xKeXLS6uDxPrV6ILuHQch9lXslqfxr2BA6', '张三', 'zhangsan@studor.com', '13800138001', 1, 1),
('student002', '$2a$10$E3DLV0A5haZ05bFBhr.xKeXLS6uDxPrV6ILuHQch9lXslqfxr2BA6', '李四', 'lisi@studor.com', '13800138002', 1, 1)
ON DUPLICATE KEY UPDATE real_name = VALUES(real_name), email = VALUES(email), phone = VALUES(phone);

-- 插入默认宿管用户（密码：staff123）
INSERT INTO sys_user (username, password, real_name, email, phone, user_type, status) VALUES
('staff001', '$2a$10$ENGeSbRs9BAj0Z2ogP21KO9JBycG9B.tahcfsAvdJLaO4no6xfDUe', '王五', 'wangwu@studor.com', '13800138003', 2, 1)
ON DUPLICATE KEY UPDATE real_name = VALUES(real_name), email = VALUES(email), phone = VALUES(phone);

-- 为用户分配角色
INSERT INTO sys_user_role (user_id, role_id) 
SELECT u.id, r.id FROM sys_user u, sys_role r 
WHERE u.username = 'admin' AND r.role_code = 'admin'
ON DUPLICATE KEY UPDATE user_id = VALUES(user_id);

INSERT INTO sys_user_role (user_id, role_id) 
SELECT u.id, r.id FROM sys_user u, sys_role r 
WHERE u.username = 'student001' AND r.role_code = 'student'
ON DUPLICATE KEY UPDATE user_id = VALUES(user_id);

INSERT INTO sys_user_role (user_id, role_id) 
SELECT u.id, r.id FROM sys_user u, sys_role r 
WHERE u.username = 'student002' AND r.role_code = 'student'
ON DUPLICATE KEY UPDATE user_id = VALUES(user_id);

INSERT INTO sys_user_role (user_id, role_id) 
SELECT u.id, r.id FROM sys_user u, sys_role r 
WHERE u.username = 'staff001' AND r.role_code = 'staff'
ON DUPLICATE KEY UPDATE user_id = VALUES(user_id);
