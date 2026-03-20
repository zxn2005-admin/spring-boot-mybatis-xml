-- 1. 创建数据库（如果不存在），指定UTF8编码（避免中文乱码）
CREATE DATABASE IF NOT EXISTS test1 
DEFAULT CHARACTER SET utf8 
DEFAULT COLLATE utf8_general_ci;

-- 2. 切换到test1数据库
USE test1;

-- 3. 关闭外键检查（避免建表报错）
SET FOREIGN_KEY_CHECKS=0;

-- 4. 创建users表（完整结构，保留你的原有字段+注释）
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
                         `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键id',
                         `userName` varchar(32) DEFAULT NULL COMMENT '用户名',
                         `passWord` varchar(32) DEFAULT NULL COMMENT '密码',
                         `user_sex` varchar(32) DEFAULT NULL COMMENT '用户性别',
                         `nick_name` varchar(32) DEFAULT NULL COMMENT '昵称',
                         PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=28 DEFAULT CHARSET=utf8 COMMENT='用户信息表';

-- 5. 开启外键检查（恢复默认配置）
SET FOREIGN_KEY_CHECKS=1;

-- 可选：插入一条测试数据（方便你启动项目后直接测试接口）
INSERT INTO `users` (userName, passWord, user_sex, nick_name)
VALUES ('test_user', '123456', '男', '测试昵称');