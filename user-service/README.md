# 用户服务 (User Service)

学生宿舍管理系统的用户服务，基于Spring Cloud微服务架构。

## 功能特性

- 用户认证与授权（JWT）
- 用户管理（学生、宿管、管理员）
- 角色管理
- 分页查询
- 状态管理

## 技术栈

- Java 17
- Spring Boot 3.5.9
- Spring Security
- MyBatis 3.0.5
- MySQL 8.0+
- JWT (JSON Web Token)

## 快速开始

### 1. 环境要求

- JDK 17+
- MySQL 8.0+
- Maven 3.6+

### 2. 数据库配置

1. 启动MySQL服务
2. 执行初始化脚本：
   ```sql
   mysql -u root -p < src/main/resources/sql/init.sql
   ```
   或者手动执行SQL文件中的语句。

### 3. 配置修改

如果需要修改数据库连接信息，请编辑 `src/main/resources/application.yaml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/user_db
    username: root
    password: root
```

### 4. 构建项目

```bash
mvnw.cmd clean package
```

### 5. 运行服务

```bash
mvnw.cmd spring-boot:run
```

或者直接运行JAR文件：

```bash
java -jar target/user-service-0.0.1-SNAPSHOT.jar
```

服务启动后，访问地址：http://localhost:8081

## API接口

### 认证接口

- `POST /api/auth/login` - 用户登录
- `POST /api/auth/refresh` - 刷新token

### 用户管理接口

- `GET /api/user/students` - 分页查询学生
- `POST /api/user/students` - 创建学生
- `GET /api/user/staffs` - 分页查询宿管
- `POST /api/user/staffs` - 创建宿管
- `PUT /api/user/{id}/status` - 修改用户状态
- `GET /api/user/{id}` - 根据ID查询用户
- `POST /api/user` - 创建用户
- `PUT /api/user/{id}` - 更新用户
- `DELETE /api/user/{id}` - 删除用户

## 默认账户

系统初始化后会创建以下默认账户：

### 管理员账户
- 用户名：`admin`
- 密码：`admin123`
- 权限：系统管理员

### 学生账户
- 用户名：`student001`
- 密码：`student123`
- 真实姓名：张三

- 用户名：`student002`
- 密码：`student123`
- 真实姓名：李四

### 宿管账户
- 用户名：`staff001`
- 密码：`staff123`
- 真实姓名：王五

## 数据库设计

### 用户表 (sys_user)
存储用户基本信息，包括用户名、密码、真实姓名、联系方式等。

### 角色表 (sys_role)
存储角色信息，包括角色编码、角色名称、描述等。

### 用户角色关系表 (sys_user_role)
存储用户与角色的关联关系。

## 项目结构

```
src/main/java/com/kavic/studor/user_service/
├── config/           # 配置类
├── controller/       # 控制器层
├── entity/          # 实体类
├── mapper/          # 数据访问层
├── service/         # 服务层
│   ├── impl/       # 服务实现
└── utils/           # 工具类
```

## 注意事项

1. 所有密码都使用BCrypt加密存储
2. JWT token有效期为24小时，refresh token有效期为7天
3. 默认开启CORS，允许所有来源访问
4. 生产环境需要修改JWT secret和数据库密码

## 故障排除

### 1. 数据库连接失败
- 检查MySQL服务是否运行
- 检查数据库连接配置
- 确认数据库用户有足够权限

### 2. 编译错误
- 确认JDK版本为17+
- 清理Maven缓存：`mvnw.cmd clean`

### 3. 启动失败
- 检查端口8081是否被占用
- 查看日志文件获取详细错误信息

## 许可证

本项目仅供学习使用。
