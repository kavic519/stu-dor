-- 学生宿舍管理系统数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS user_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS dorm_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS checkin_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS nacos_config CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用user_db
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关系表';

-- 使用dorm_db
USE dorm_db;

-- 楼宇表
CREATE TABLE IF NOT EXISTS building (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '楼宇ID',
    building_code VARCHAR(50) NOT NULL UNIQUE COMMENT '楼宇编号',
    building_name VARCHAR(100) NOT NULL COMMENT '楼宇名称',
    building_type TINYINT NOT NULL DEFAULT 1 COMMENT '楼宇类型：1-男生楼，2-女生楼，3-混合楼',
    total_floors INT NOT NULL COMMENT '总层数',
    total_rooms INT NOT NULL COMMENT '总房间数',
    description VARCHAR(500) COMMENT '楼宇描述',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-停用，1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_building_code (building_code),
    INDEX idx_building_type (building_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='楼宇表';

-- 宿舍表
CREATE TABLE IF NOT EXISTS dormitory (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '宿舍ID',
    building_id BIGINT NOT NULL COMMENT '楼宇ID',
    room_number VARCHAR(20) NOT NULL COMMENT '房间号',
    floor INT NOT NULL COMMENT '所在楼层',
    room_type TINYINT NOT NULL DEFAULT 1 COMMENT '房间类型：1-四人间，2-六人间，3-八人间',
    total_beds INT NOT NULL COMMENT '总床位数',
    occupied_beds INT DEFAULT 0 COMMENT '已占用床位数',
    room_status TINYINT NOT NULL DEFAULT 1 COMMENT '房间状态：0-维修中，1-可入住，2-已满员',
    description VARCHAR(500) COMMENT '房间描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    UNIQUE KEY uk_building_room (building_id, room_number),
    INDEX idx_building_id (building_id),
    INDEX idx_room_status (room_status),
    FOREIGN KEY (building_id) REFERENCES building(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宿舍表';

-- 床位表
CREATE TABLE IF NOT EXISTS bed (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '床位ID',
    dormitory_id BIGINT NOT NULL COMMENT '宿舍ID',
    bed_number VARCHAR(10) NOT NULL COMMENT '床位号',
    bed_status TINYINT NOT NULL DEFAULT 0 COMMENT '床位状态：0-空闲，1-已分配，2-维修中',
    student_id BIGINT COMMENT '学生ID',
    description VARCHAR(500) COMMENT '床位描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    UNIQUE KEY uk_dormitory_bed (dormitory_id, bed_number),
    INDEX idx_dormitory_id (dormitory_id),
    INDEX idx_bed_status (bed_status),
    INDEX idx_student_id (student_id),
    FOREIGN KEY (dormitory_id) REFERENCES dormitory(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='床位表';

-- 使用checkin_db
USE checkin_db;

-- 入住申请表
CREATE TABLE IF NOT EXISTS checkin_application (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '申请ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    application_type TINYINT NOT NULL DEFAULT 1 COMMENT '申请类型：1-入住申请，2-调换申请',
    preferred_building_type TINYINT COMMENT '偏好楼宇类型：1-男生楼，2-女生楼',
    preferred_room_type TINYINT COMMENT '偏好房间类型：1-四人间，2-六人间，3-八人间',
    reason TEXT COMMENT '申请理由',
    application_status TINYINT NOT NULL DEFAULT 0 COMMENT '申请状态：0-待审核，1-已通过，2-已拒绝，3-已取消',
    audit_user_id BIGINT COMMENT '审核人ID',
    audit_time DATETIME COMMENT '审核时间',
    audit_remark VARCHAR(500) COMMENT '审核备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_student_id (student_id),
    INDEX idx_application_status (application_status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入住申请表';

-- 住宿记录表
CREATE TABLE IF NOT EXISTS accommodation_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    bed_id BIGINT NOT NULL COMMENT '床位ID',
    checkin_date DATE NOT NULL COMMENT '入住日期',
    expected_checkout_date DATE COMMENT '预计退宿日期',
    actual_checkout_date DATE COMMENT '实际退宿日期',
    record_status TINYINT NOT NULL DEFAULT 1 COMMENT '记录状态：1-在住，2-已退宿',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    UNIQUE KEY uk_student_active (student_id, record_status),
    INDEX idx_student_id (student_id),
    INDEX idx_bed_id (bed_id),
    INDEX idx_record_status (record_status),
    INDEX idx_checkin_date (checkin_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='住宿记录表';

-- 调换申请表
CREATE TABLE IF NOT EXISTS swap_application (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '调换ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    current_bed_id BIGINT NOT NULL COMMENT '当前床位ID',
    target_bed_id BIGINT COMMENT '目标床位ID',
    swap_reason TEXT COMMENT '调换理由',
    application_status TINYINT NOT NULL DEFAULT 0 COMMENT '申请状态：0-待审核，1-已通过，2-已拒绝，3-已取消',
    audit_user_id BIGINT COMMENT '审核人ID',
    audit_time DATETIME COMMENT '审核时间',
    audit_remark VARCHAR(500) COMMENT '审核备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    INDEX idx_student_id (student_id),
    INDEX idx_application_status (application_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调换申请表';

-- 插入初始数据
USE user_db;

-- 插入默认角色
INSERT INTO sys_role (role_code, role_name, description, status) VALUES
('ROLE_STUDENT', '学生', '普通学生角色', 1),
('ROLE_DORM_MANAGER', '宿管', '宿舍管理员角色', 1),
('ROLE_ADMIN', '管理员', '系统管理员角色', 1)
ON DUPLICATE KEY UPDATE role_name = VALUES(role_name), description = VALUES(description);

-- 插入默认管理员用户（密码：admin123）
INSERT INTO sys_user (username, password, real_name, email, user_type, status) VALUES
('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', 'admin@dorm.com', 3, 1)
ON DUPLICATE KEY UPDATE real_name = VALUES(real_name), email = VALUES(email);

-- 为用户分配角色
SET @admin_id = (SELECT id FROM sys_user WHERE username = 'admin');
SET @admin_role_id = (SELECT id FROM sys_role WHERE role_code = 'ROLE_ADMIN');

INSERT INTO sys_user_role (user_id, role_id) 
SELECT @admin_id, @admin_role_id
WHERE NOT EXISTS (SELECT 1 FROM sys_user_role WHERE user_id = @admin_id AND role_id = @admin_role_id);

-- 插入示例学生用户（密码：student123）
INSERT INTO sys_user (username, password, real_name, email, user_type, status) VALUES
('student001', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '张三', 'zhangsan@student.com', 1, 1),
('student002', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '李四', 'lisi@student.com', 1, 1)
ON DUPLICATE KEY UPDATE real_name = VALUES(real_name), email = VALUES(email);

-- 为学生分配角色
SET @student_role_id = (SELECT id FROM sys_role WHERE role_code = 'ROLE_STUDENT');

INSERT INTO sys_user_role (user_id, role_id)
SELECT id, @student_role_id FROM sys_user WHERE username IN ('student001', 'student002') AND user_type = 1
AND NOT EXISTS (SELECT 1 FROM sys_user_role ur WHERE ur.user_id = sys_user.id AND ur.role_id = @student_role_id);

-- 使用dorm_db插入示例数据
USE dorm_db;

-- 插入示例楼宇
INSERT INTO building (building_code, building_name, building_type, total_floors, total_rooms, description, status) VALUES
('B001', '男生1号楼', 1, 6, 120, '男生宿舍楼，主要住大一、大二学生', 1),
('B002', '女生2号楼', 2, 6, 120, '女生宿舍楼，主要住大一、大二学生', 1),
('B003', '研究生楼', 3, 10, 200, '研究生宿舍楼，男女分层', 1)
ON DUPLICATE KEY UPDATE building_name = VALUES(building_name), description = VALUES(description);

-- 插入示例宿舍
SET @building1_id = (SELECT id FROM building WHERE building_code = 'B001');
SET @building2_id = (SELECT id FROM building WHERE building_code = 'B002');

INSERT INTO dormitory (building_id, room_number, floor, room_type, total_beds, occupied_beds, room_status, description) VALUES
(@building1_id, '101', 1, 1, 4, 0, 1, '一楼101房间，四人间'),
(@building1_id, '102', 1, 2, 6, 0, 1, '一楼102房间，六人间'),
(@building1_id, '201', 2, 1, 4, 0, 1, '二楼201房间，四人间'),
(@building2_id, '101', 1, 1, 4, 0, 1, '女生楼101房间，四人间'),
(@building2_id, '102', 1, 2, 6, 0, 1, '女生楼102房间，六人间')
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- 插入示例床位
SET @dorm101_id = (SELECT id FROM dormitory WHERE room_number = '101' AND building_id = @building1_id);
SET @dorm102_id = (SELECT id FROM dormitory WHERE room_number = '102' AND building_id = @building1_id);

INSERT INTO bed (dormitory_id, bed_number, bed_status, description) VALUES
(@dorm101_id, 'A', 0, '靠窗床位'),
(@dorm101_id, 'B', 0, '中间床位'),
(@dorm101_id, 'C', 0, '中间床位'),
(@dorm101_id, 'D', 0, '靠门床位'),
(@dorm102_id, 'A', 0, '靠窗上铺'),
(@dorm102_id, 'B', 0, '靠窗下铺'),
(@dorm102_id, 'C', 0, '中间上铺'),
(@dorm102_id, 'D', 0, '中间下铺'),
(@dorm102_id, 'E', 0, '靠门上铺'),
(@dorm102_id, 'F', 0, '靠门下铺')
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- 输出完成信息
SELECT '数据库初始化完成！' AS message;
