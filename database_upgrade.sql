-- =============================================
-- 用户管理系统数据库升级脚本
-- 新增功能：头像存储、创建时间、更新时间、状态标识
-- =============================================

USE test1;

-- 1. 扩展users表结构
ALTER TABLE `users` 
ADD COLUMN `avatar` VARCHAR(255) NULL COMMENT '用户头像URL' AFTER `nick_name`,
ADD COLUMN `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间' AFTER `avatar`,
ADD COLUMN `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER `create_time`,
ADD COLUMN `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '用户状态：0-禁用，1-启用' AFTER `update_time`;

-- 2. 创建操作日志表
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
  `id` BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT(20) NULL COMMENT '操作人ID',
  `user_name` VARCHAR(32) NULL COMMENT '操作人用户名',
  `operation` VARCHAR(100) NOT NULL COMMENT '操作描述',
  `method` VARCHAR(200) NULL COMMENT '方法名',
  `params` TEXT NULL COMMENT '请求参数',
  `ip` VARCHAR(50) NULL COMMENT 'IP地址',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='操作日志表';

-- 3. 插入测试数据（密码已加密：123456）
INSERT INTO `users` (userName, passWord, user_sex, nick_name, status)
VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKZbyJ4i', 'MAN', '管理员', 1),
('test', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKZbyJ4i', 'WOMAN', '测试用户', 1);
