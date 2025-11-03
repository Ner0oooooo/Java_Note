-- 测试数据库连接和数据的SQL脚本
-- 请在MySQL客户端或Navicat中执行

-- 1. 检查数据库是否存在
SHOW DATABASES LIKE 'db_lbj_note';

-- 2. 使用数据库
USE db_lbj_note;

-- 3. 检查表是否存在
SHOW TABLES;

-- 4. 检查用户表结构
DESCRIBE tb_user;

-- 5. 查看用户数据
SELECT * FROM tb_user;

-- 6. 测试用户查询（模拟Java代码中的查询）
SELECT userId,uname,upwd,nick,mood,head,userId FROM tb_user WHERE uname = 'admin';