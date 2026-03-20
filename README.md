# 用户管理系统 API 文档

## 项目简介

基于 Spring Boot 3.0 + MyBatis 3.0 构建的用户管理系统，采用 MVC 架构模式，提供完整的用户管理功能。

## 技术栈

- Spring Boot 3.0
- MyBatis 3.0
- MySQL 8.0+
- Redis
- Spring Security + JWT
- Swagger/OpenAPI 3.0

## 功能特性

### 1. 基础功能
- ✅ 用户列表分页查询
- ✅ 多条件搜索（用户名、性别、昵称）
- ✅ 批量操作（批量新增/删除）

### 2. 安全机制
- ✅ BCrypt 密码加密
- ✅ JWT 认证登录
- ✅ 接口权限控制

### 3. 用户体验
- ✅ 统一 API 响应格式
- ✅ 全局异常处理
- ✅ 请求参数校验
- ✅ Swagger API 文档

### 4. 高级功能
- ✅ 用户头像上传
- ✅ 操作日志记录
- ✅ 数据导出 Excel
- ✅ Redis 缓存

## 快速开始

### 1. 环境准备

确保已安装以下环境：
- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+

### 2. 数据库配置

```bash
# 创建数据库并导入初始数据
mysql -u root -p < users.sql

# 执行数据库升级脚本
mysql -u root -p test1 < database_upgrade.sql
```

### 3. 修改配置

编辑 `src/main/resources/application.properties`，修改数据库和 Redis 连接信息：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/test1
spring.datasource.username=root
spring.datasource.password=your_password

spring.data.redis.host=localhost
spring.data.redis.port=6379
```

### 4. 运行项目

```bash
mvn spring-boot:run
```

### 5. 访问 Swagger 文档

启动成功后，访问：http://localhost:8080/swagger-ui/index.html

## API 接口说明

### 认证接口

#### 用户登录
```
POST /api/auth/login
Content-Type: application/json

{
  "username": "test_user",
  "password": "123456"
}

Response:
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "type": "Bearer",
    "username": "test_user"
  }
}
```

#### 用户注册
```
POST /api/auth/register
Content-Type: application/json

{
  "username": "new_user",
  "password": "123456",
  "nickName": "新用户",
  "userSex": "MAN"
}
```

### 用户管理接口

所有用户管理接口都需要在请求头中携带 JWT Token：
```
Authorization: Bearer <token>
```

#### 获取所有用户
```
GET /api/users
```

#### 分页查询用户
```
GET /api/users/page?pageNum=1&pageSize=10&userName=test&userSex=MAN&nickName=测试
```

#### 获取单个用户
```
GET /api/users/{id}
```

#### 创建用户
```
POST /api/users
Content-Type: application/json

{
  "userName": "test",
  "passWord": "123456",
  "userSex": "MAN",
  "nickName": "测试用户"
}
```

#### 更新用户
```
PUT /api/users/{id}
Content-Type: application/json

{
  "userName": "updated",
  "nickName": "更新后的昵称"
}
```

#### 删除用户
```
DELETE /api/users/{id}
```

#### 批量新增用户
```
POST /api/users/batch
Content-Type: application/json

{
  "users": [
    {
      "userName": "user1",
      "passWord": "123456",
      "userSex": "MAN"
    },
    {
      "userName": "user2",
      "passWord": "123456",
      "userSex": "WOMAN"
    }
  ]
}
```

#### 批量删除用户
```
DELETE /api/users/batch
Content-Type: application/json

{
  "ids": [1, 2, 3]
}
```

#### 导出用户数据
```
GET /api/users/export
```

#### 上传用户头像
```
POST /api/users/avatar/{id}
Content-Type: multipart/form-data

file: <图片文件>
```

## 项目结构

```
src/main/java/com/neo/
├── annotation/          # 自定义注解
├── aspect/              # AOP 切面
├── common/              # 公共类（统一响应、异常等）
├── config/              # 配置类
├── dto/                 # 数据传输对象
├── enums/               # 枚举类
├── mapper/              # MyBatis Mapper 接口
├── model/               # 实体类
├── security/            # 安全相关类
├── service/             # 业务逻辑层
│   └── impl/
└── web/                 # 控制器层

src/main/resources/
├── mybatis/
│   ├── mapper/          # MyBatis XML 映射文件
│   └── mybatis-config.xml
└── application.properties

src/test/                # 测试代码
```

## 测试

运行单元测试：
```bash
mvn test
```

## 注意事项

1. 首次运行前请确保已创建数据库并执行 SQL 脚本
2. Redis 服务需要提前启动
3. JWT Token 默认有效期为 24 小时
4. 文件上传大小限制为 10MB
5. 生产环境请修改 JWT 密钥配置

## 许可证

Apache License 2.0
