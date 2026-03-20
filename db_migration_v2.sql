-- ============================================
-- 数据库迁移脚本 V2
-- 用户管理系统增强功能
-- ============================================

USE test1;

-- 1. 修改 users 表，添加新字段
ALTER TABLE users
    ADD COLUMN avatar VARCHAR(255) DEFAULT NULL COMMENT '用户头像URL' AFTER nick_name,
    ADD COLUMN create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间' AFTER avatar,
    ADD COLUMN update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间' AFTER create_time;

-- 2. 修改 passWord 字段长度，以存储 BCrypt 加密后的密码（通常60个字符）
ALTER TABLE users
    MODIFY COLUMN passWord VARCHAR(100) DEFAULT NULL COMMENT '密码（BCrypt加密）';

-- 3. 添加索引优化查询性能
CREATE INDEX idx_username ON users(userName);
CREATE INDEX idx_user_sex ON users(user_sex);
CREATE INDEX idx_create_time ON users(create_time);

-- 4. 创建操作日志表
CREATE TABLE IF NOT EXISTS operation_logs (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT(20) DEFAULT NULL COMMENT '操作用户ID',
    username VARCHAR(32) DEFAULT NULL COMMENT '操作用户名',
    operation VARCHAR(100) NOT NULL COMMENT '操作类型',
    method VARCHAR(200) DEFAULT NULL COMMENT '请求方法',
    params TEXT DEFAULT NULL COMMENT '请求参数',
    ip VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    duration INT DEFAULT NULL COMMENT '执行时长（毫秒）',
    status TINYINT DEFAULT 1 COMMENT '操作状态（0-失败，1-成功）',
    error_msg TEXT DEFAULT NULL COMMENT '错误信息',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='操作日志表';

-- 5. 更新现有数据（如果有的话）
UPDATE users SET create_time = NOW(), update_time = NOW() WHERE create_time IS NULL;

-- 6. 插入测试数据（使用 BCrypt 加密的密码：123456）
-- 密码加密后的值：$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO
INSERT INTO users (userName, passWord, user_sex, nick_name, avatar, create_time, update_time)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', 'MAN', '管理员', NULL, NOW(), NOW())
ON DUPLICATE KEY UPDATE passWord = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO';

INSERT INTO users (userName, passWord, user_sex, nick_name, avatar, create_time, update_time)
VALUES ('test_user', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', 'WOMAN', '测试用户', NULL, NOW(), NOW())
ON DUPLICATE KEY UPDATE passWord = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO';

-- 7. 插入更多测试数据
INSERT INTO users (userName, passWord, user_sex, nick_name, avatar, create_time, update_time)
VALUES
    ('zhangsan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', 'MAN', '张三', NULL, NOW(), NOW()),
    ('lisi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', 'WOMAN', '李四', NULL, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY)),
    ('wangwu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', 'MAN', '王五', NULL, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
    ('zhaoliu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', 'WOMAN', '赵六', NULL, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY)),
    ('sunqi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', 'MAN', '孙七', NULL, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY))
ON DUPLICATE KEY UPDATE userName = VALUES(userName);
