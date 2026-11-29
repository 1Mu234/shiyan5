-- ============================================================
-- 图书管理系统 - 数据库初始化脚本
-- MySQL 8.0+
-- 字符集：utf8mb4
-- Phase1：book 表
-- Phase3：reader / borrow_record 表
-- Phase5：user 表（登录鉴权）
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

-- ========== 读者表（Phase3） ==========
DROP TABLE IF EXISTS reader;
CREATE TABLE reader (
    id          INT UNSIGNED AUTO_INCREMENT PRIMARY KEY  COMMENT '主键',
    name        VARCHAR(50)  NOT NULL                        COMMENT '姓名',
    card_no     VARCHAR(30)  NOT NULL UNIQUE                  COMMENT '借书证号',
    gender      VARCHAR(4)   DEFAULT NULL                     COMMENT '性别',
    phone       VARCHAR(20)  DEFAULT NULL                     COMMENT '电话',
    email       VARCHAR(100) DEFAULT NULL                     COMMENT '邮箱',
    address     VARCHAR(200) DEFAULT NULL                     COMMENT '住址',
    status      TINYINT      DEFAULT 1                        COMMENT '状态 1=正常 0=停用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP        COMMENT '登记时间',
    INDEX idx_card (card_no),
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='读者表';

-- ========== 借阅记录表（Phase3） ==========
DROP TABLE IF EXISTS borrow_record;
CREATE TABLE borrow_record (
    id           INT UNSIGNED AUTO_INCREMENT PRIMARY KEY  COMMENT '主键',
    book_id      INT UNSIGNED NOT NULL                      COMMENT '图书ID',
    reader_id    INT UNSIGNED NOT NULL                      COMMENT '读者ID',
    borrow_date  DATE         NOT NULL                      COMMENT '借出日期',
    due_date     DATE         NOT NULL                      COMMENT '应还日期',
    return_date  DATE         DEFAULT NULL                  COMMENT '实际归还日期',
    status       VARCHAR(16)  DEFAULT 'BORROWED'            COMMENT 'BORROWED=借阅中 / RETURNED=已归还 / OVERDUE=逾期',
    note         VARCHAR(200) DEFAULT NULL                  COMMENT '备注',
    INDEX idx_book   (book_id),
    INDEX idx_reader (reader_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='借阅记录表';

-- ========== 管理员用户表（Phase5） ==========
DROP TABLE IF EXISTS user;
CREATE TABLE user (
    id           INT UNSIGNED AUTO_INCREMENT PRIMARY KEY  COMMENT '主键',
    username     VARCHAR(50)  NOT NULL UNIQUE                COMMENT '登录账号',
    password     VARCHAR(100) NOT NULL                      COMMENT '密码（BCrypt）',
    real_name    VARCHAR(50)  DEFAULT NULL                  COMMENT '真实姓名',
    role         VARCHAR(20)  DEFAULT 'ADMIN'                COMMENT '角色 ADMIN',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP      COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ============================================================
-- 测试数据
-- ============================================================

-- 图书
INSERT INTO book (title, author, isbn, publisher, publish_date, price, stock, description) VALUES
('深入理解计算机系统', 'Randal E. Bryant', '978-7-111-54493-7', '机械工业出版社', '2016-11-01', 139.00, 15, '计算机系统领域经典教材'),
('Java核心技术 卷I',   'Cay S. Horstmann',  '978-7-111-54742-7', '机械工业出版社', '2016-08-01', 119.00, 20, 'Java 8-11 核心技术权威指南'),
('Effective Java',     'Joshua Bloch',      '978-7-111-61272-5', '机械工业出版社', '2019-01-01',  79.00,  8, 'Java最佳实践经典著作'),
('Head First Servlet & JSP', 'Bryan Basham', '978-7-5083-5384-6', '中国电力出版社', '2008-07-01',  68.00,  3, 'Servlet/JSP 入门经典'),
('Tomcat权威指南',      'Jason Brittain',    '978-7-5083-7100-6', '中国电力出版社', '2009-01-01',  68.00,  0, '缺书中');

-- 读者
INSERT INTO reader (name, card_no, gender, phone, email, address) VALUES
('张小明', 'R20240001', '男', '13800138001', 'zhangxm@example.com', '海淀区学院路 1 号'),
('李雷',   'R20240002', '男', '13800138002', 'lilei@example.com',   '朝阳区建国路 88 号'),
('韩梅梅', 'R20240003', '女', '13800138003', 'hanmm@example.com',   '西城区金融街 3 号'),
('王芳',   'R20240004', '女', '13800138004', 'wangf@example.com',    '东城区王府井大街');

-- 管理员（密码 123456 的 MD5：e10adc3949ba59abbe56e057f20f883e）
INSERT INTO user (username, password, real_name, role) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 'ADMIN');

SELECT '✅ 数据库 library 初始化完成' AS result;
