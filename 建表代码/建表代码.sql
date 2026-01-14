-- 1. 创建数据库并选择
CREATE DATABASE IF NOT EXISTS library_db
  DEFAULT CHARSET utf8mb4
  COLLATE utf8mb4_general_ci;

USE library_db;

-- 2. 读者表
DROP TABLE IF EXISTS reader;
CREATE TABLE reader (
    reader_id      INT PRIMARY KEY AUTO_INCREMENT,
    name           VARCHAR(50) NOT NULL,
    gender         CHAR(1),
    phone          VARCHAR(20),
    id_card        VARCHAR(20),      -- 身份证或学号
    register_date  DATE NOT NULL,
    status         VARCHAR(20) DEFAULT 'normal'  -- normal / paused / cancelled
);

-- 3. 图书分类表
DROP TABLE IF EXISTS category;
CREATE TABLE category (
    category_id   INT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(50) NOT NULL
);

-- 4. 图书书目表
DROP TABLE IF EXISTS book;
CREATE TABLE book (
    book_id       INT PRIMARY KEY AUTO_INCREMENT,
    title         VARCHAR(100) NOT NULL,
    author        VARCHAR(100),
    publisher     VARCHAR(100),
    isbn          VARCHAR(20),
    price         DECIMAL(10,2),
    category_id   INT,
    CONSTRAINT fk_book_category
        FOREIGN KEY (category_id) REFERENCES category(category_id)
);

-- 5. 图书副本表（每一册实体书）
DROP TABLE IF EXISTS book_copy;
CREATE TABLE book_copy (
    copy_id       INT PRIMARY KEY AUTO_INCREMENT,
    book_id       INT NOT NULL,
    location      VARCHAR(100),      -- 书架位置
    status        VARCHAR(20) DEFAULT 'available', -- available / borrowed / lost / damaged
    CONSTRAINT fk_copy_book
        FOREIGN KEY (book_id) REFERENCES book(book_id)
);

-- 6. 借阅记录表
DROP TABLE IF EXISTS borrow_record;
CREATE TABLE borrow_record (
    borrow_id         INT PRIMARY KEY AUTO_INCREMENT,
    reader_id         INT NOT NULL,
    copy_id           INT NOT NULL,
    borrow_date       DATE NOT NULL,
    due_date          DATE NOT NULL,      -- 应还日期
    return_date       DATE,               -- 实际归还日期
    status            VARCHAR(20) DEFAULT 'borrowed',  -- borrowed / returned / lost
    CONSTRAINT fk_borrow_reader
        FOREIGN KEY (reader_id) REFERENCES reader(reader_id),
    CONSTRAINT fk_borrow_copy
        FOREIGN KEY (copy_id) REFERENCES book_copy(copy_id)
);

-- 7. 预约表
DROP TABLE IF EXISTS reservation;
CREATE TABLE reservation (
    reservation_id    INT PRIMARY KEY AUTO_INCREMENT,
    reader_id         INT NOT NULL,
    book_id           INT NOT NULL,
    reservation_date  DATETIME NOT NULL,
    status            VARCHAR(20) DEFAULT 'active',  -- active / completed / cancelled
    CONSTRAINT fk_resv_reader
        FOREIGN KEY (reader_id) REFERENCES reader(reader_id),
    CONSTRAINT fk_resv_book
        FOREIGN KEY (book_id) REFERENCES book(book_id)
);

-- 8. 罚款记录表
DROP TABLE IF EXISTS fine_record;
CREATE TABLE fine_record (
    fine_id       INT PRIMARY KEY AUTO_INCREMENT,
    borrow_id     INT NOT NULL,
    reader_id     INT NOT NULL,
    amount        DECIMAL(10,2) NOT NULL,
    created_time  DATETIME NOT NULL,
    status        VARCHAR(20) DEFAULT 'unpaid',  -- unpaid / paid
    CONSTRAINT fk_fine_borrow
        FOREIGN KEY (borrow_id) REFERENCES borrow_record(borrow_id),
    CONSTRAINT fk_fine_reader
        FOREIGN KEY (reader_id) REFERENCES reader(reader_id)
);

-- 9. 管理员/馆员表
DROP TABLE IF EXISTS staff;
CREATE TABLE staff (
    staff_id   INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50) NOT NULL UNIQUE,
    name       VARCHAR(50) NOT NULL,
    role       VARCHAR(20) NOT NULL,
    phone      VARCHAR(20),
    status     VARCHAR(20) NOT NULL DEFAULT 'active'  -- 'active' / 'disabled'
);

-- 初始化部分分类数据
INSERT INTO category(category_name) VALUES
('计算机'),
('文学'),
('历史'),
('哲学'),
('艺术'),
('经济'),
('管理'),
('外语'),
('自然科学'),
('其他');

-- 索引
-- 借阅记录按读者和副本查询
CREATE INDEX idx_borrow_reader ON borrow_record(reader_id);
CREATE INDEX idx_borrow_copy   ON borrow_record(copy_id);

-- 罚款记录按读者和状态查询
CREATE INDEX idx_fine_reader_status ON fine_record(reader_id, status);
CREATE INDEX idx_fine_time          ON fine_record(created_time);

-- 预约记录按读者和图书查询
CREATE INDEX idx_reservation_reader ON reservation(reader_id);
CREATE INDEX idx_reservation_book   ON reservation(book_id);

-- 视图：图书借阅统计
CREATE VIEW v_book_borrow_stat AS
SELECT
    b.book_id,
    b.title,
    COUNT(*) AS borrow_count
FROM borrow_record br
JOIN book_copy bc ON br.copy_id = bc.copy_id
JOIN book b ON bc.book_id = b.book_id
GROUP BY b.book_id, b.title;

-- 视图：读者借阅与未缴罚款汇总
CREATE VIEW v_reader_summary AS
SELECT
    r.reader_id,
    r.name,
    COUNT(DISTINCT br.borrow_id) AS borrow_times,
    IFNULL(SUM(CASE WHEN f.status = 'unpaid' THEN f.amount ELSE 0 END), 0) AS unpaid_fine
FROM reader r
LEFT JOIN borrow_record br ON r.reader_id = br.reader_id
LEFT JOIN fine_record f ON r.reader_id = f.reader_id
GROUP BY r.reader_id, r.name;
