# 项目启动前检查清单

## 修复的问题汇总

### ✅ 已修复的问题

#### 1. MySQL 驱动依赖（严重）
**问题：** Spring Boot 3.0 中 `mysql-connector-java` 已被弃用
**修复：** 更换为 `mysql-connector-j`
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

#### 2. MyBatis 配置冲突（严重）
**问题：** 同时使用了 `mybatis.config-location` 和 `mybatis.configuration.*` 配置
**修复：** 移除 `mybatis.config-location` 配置

#### 3. 头像上传空指针风险（中等）
**问题：** `fileName.substring(fileName.lastIndexOf("."))` 可能抛出空指针或索引越界
**修复：** 添加空值检查和更安全的扩展名提取逻辑

#### 4. 操作日志参数序列化问题（低）
**问题：** 参数 `toString()` 可能失败或返回过长字符串
**修复：** 添加异常处理和长度限制

#### 5. 数据库脚本 ON DUPLICATE KEY UPDATE（低）
**问题：** 最后一个 INSERT 语句的 ON DUPLICATE KEY UPDATE 语法有误
**修复：** 已修正为正确的语法

---

## 启动前必需步骤

### 1. 数据库准备
```bash
# 登录 MySQL
mysql -u root -p

# 执行迁移脚本
source /Users/edy/Desktop/zxh/spring-boot-mybatis-xml/db_migration_v2.sql
```

### 2. 配置文件检查
编辑 `application.properties`，确认以下配置：

```properties
# 数据库配置（必须修改）
spring.datasource.url=jdbc:mysql://localhost:3306/test1?serverTimezone=UTC&useUnicode=true&characterEncoding=utf-8&useSSL=true
spring.datasource.username=your_username
spring.datasource.password=your_password

# Redis 配置（如不使用 Redis，可以注释掉）
# spring.redis.host=localhost
# spring.redis.port=6379
```

### 3. 创建上传目录
```bash
mkdir -p /Users/edy/Desktop/zxh/spring-boot-mybatis-xml/uploads/avatars
```

### 4. 确保 MySQL 服务运行
```bash
# macOS
brew services start mysql

# 或检查状态
brew services list | grep mysql
```

### 5. 确保 Redis 服务运行（可选）
```bash
# macOS
brew services start redis

# 或检查状态
redis-cli ping
```

---

## 启动项目

### 方式一：使用 Maven
```bash
cd /Users/edy/Desktop/zxh/spring-boot-mybatis-xml
mvn clean compile
mvn spring-boot:run
```

### 方式二：使用 IDE
1. 在 IDE 中打开项目
2. 等待 Maven 依赖下载完成
3. 运行 `MybatisXmlApplication.java`

---

## 验证启动成功

### 1. 检查控制台输出
- 无 ERROR 级别日志
- 出现 `Started MybatisXmlApplication in x.xxx seconds`
- Tomcat 启动在端口 8080

### 2. 测试接口
```bash
# 测试登录接口
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"userName":"admin","passWord":"123456"}'

# 预期返回：{"code":200,"message":"登录成功","data":{"token":"..."}}
```

### 3. 访问 Swagger 文档
打开浏览器访问：http://localhost:8080/swagger-ui.html

---

## 常见问题排查

### 问题 1：数据库连接失败
**症状：** `Communications link failure`
**解决：**
1. 检查 MySQL 服务是否运行
2. 检查用户名密码是否正确
3. 检查数据库 `test1` 是否存在

### 问题 2：Redis 连接失败
**症状：** `Connection refused`
**解决：**
1. 如果不想使用 Redis，注释掉 Redis 相关配置
2. 或启动 Redis 服务

### 问题 3：端口被占用
**症状：** `Port 8080 was already in use`
**解决：**
```bash
# 查找占用 8080 的进程
lsof -i :8080

# 杀掉进程
kill -9 <PID>

# 或在 application.properties 中修改端口
server.port=8081
```

### 问题 4：MyBatis 绑定错误
**症状：** `Invalid bound statement (not found)`
**解决：**
1. 检查 XML 文件是否在 `resources/mybatis/mapper/` 目录
2. 检查 namespace 是否与 Mapper 接口全路径一致
3. 检查方法名是否匹配

---

## 测试账号

```
用户名: admin
密码: 123456

用户名: test_user
密码: 123456
```

---

## 项目已就绪 ✅

所有已知问题已修复，项目可以安全启动！
