-- ============================================================
-- 图书管理系统 - 数据库初始化脚本
-- MySQL 8.0+
-- 字符集：utf8mb4
-- ============================================================

CREATE DATABASE IF NOT EXISTS library
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE library;

-- ========== 图书表 ==========
DROP TABLE IF EXISTS book;
CREATE TABLE book (
    id            INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    title         VARCHAR(200)  NOT NULL                   COMMENT '书名',
    author        VARCHAR(100)  DEFAULT NULL               COMMENT '作者',
    isbn          VARCHAR(20)   DEFAULT NULL               COMMENT 'ISBN',
    publisher     VARCHAR(100)  DEFAULT NULL               COMMENT '出版社',
    publish_date  DATE          DEFAULT NULL               COMMENT '出版日期',
    price         DECIMAL(10,2) DEFAULT 0.00               COMMENT '价格',
    stock         INT UNSIGNED  DEFAULT 0                  COMMENT '库存',
    description   TEXT          DEFAULT NULL               COMMENT '简介',
    create_time   DATETIME      DEFAULT CURRENT_TIMESTAMP  COMMENT '创建时间',
    INDEX idx_title (title),
    INDEX idx_isbn  (isbn)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='图书表';

-- ========== 测试数据 ==========
INSERT INTO book (title, author, isbn, publisher, publish_date, price, stock, description) VALUES
('深入理解计算机系统', 'Randal E. Bryant', '978-7-111-54493-7', '机械工业出版社', '2016-11-01', 139.00, 15, '计算机系统领域经典教材'),
('Java核心技术 卷I',   'Cay S. Horstmann',  '978-7-111-54742-7', '机械工业出版社', '2016-08-01', 119.00, 20, 'Java 8-11 核心技术权威指南'),
('Effective Java',     'Joshua Bloch',      '978-7-111-61272-5', '机械工业出版社', '2019-01-01',  79.00,  8, 'Java最佳实践经典著作'),
('Head First Servlet & JSP', 'Bryan Basham', '978-7-5083-5384-6', '中国电力出版社', '2008-07-01',  68.00,  3, 'Servlet/JSP 入门经典'),
('Tomcat权威指南',      'Jason Brittain',    '978-7-5083-7100-6', '中国电力出版社', '2009-01-01',  68.00,  0, '缺书中');

SELECT '✅ 数据库 library 初始化完成' AS result;
