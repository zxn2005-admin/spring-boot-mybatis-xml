-- 1. 创建数据库（如果不存在），指定UTF8编码（避免中文乱码）
CREATE DATABASE IF NOT EXISTS test1 
DEFAULT CHARACTER SET utf8mb4 
DEFAULT COLLATE utf8mb4_unicode_ci;

-- 2. 切换到test1数据库
USE test1;

-- 3. 关闭外键检查（避免建表报错）
SET FOREIGN_KEY_CHECKS=0;

-- 4. 创建users表（完整结构，包含所有字段）
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `userName` varchar(32) DEFAULT NULL COMMENT '用户名',
    `passWord` varchar(255) DEFAULT NULL COMMENT '密码（BCrypt加密）',
    `user_sex` varchar(32) DEFAULT NULL COMMENT '用户性别',
    `nick_name` varchar(32) DEFAULT NULL COMMENT '昵称',
    `avatar` varchar(255) DEFAULT NULL COMMENT '用户头像',
    `status` tinyint(1) DEFAULT 1 COMMENT '用户状态：0-禁用，1-启用',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_username` (`userName`),
    KEY `idx_user_sex` (`user_sex`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

-- 5. 创建操作日志表
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
    `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` varchar(50) DEFAULT NULL COMMENT '操作用户',
    `operation` varchar(100) DEFAULT NULL COMMENT '操作描述',
    `method` varchar(200) DEFAULT NULL COMMENT '操作方法',
    `params` text COMMENT '请求参数',
    `ip` varchar(50) DEFAULT NULL COMMENT 'IP地址',
    `execution_time` bigint(20) DEFAULT NULL COMMENT '执行时长(毫秒)',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_username` (`username`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 6. 开启外键检查（恢复默认配置）
SET FOREIGN_KEY_CHECKS=1;

-- 7. 插入测试数据（密码为123456的BCrypt加密值）
INSERT INTO `users` (userName, passWord, user_sex, nick_name, status) VALUES
('test_user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'MAN', '测试用户', 1),
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'MAN', '管理员', 1);
