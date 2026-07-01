-- ============================================
-- 校园轻食预定系统 数据库初始化脚本
-- Database: light_meal
-- ============================================

DROP DATABASE IF EXISTS light_meal;
CREATE DATABASE light_meal
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE light_meal;

-- ============================================
-- 1. 商品分类表
-- ============================================
CREATE TABLE category (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(32)  NOT NULL,
    sort        INT          DEFAULT 0    COMMENT '排序值，越小越靠前',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '商品分类';

-- ============================================
-- 2. 轻食商品表
-- ============================================
CREATE TABLE product (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(64)    NOT NULL,
    category_id INT            NOT NULL,
    price       DECIMAL(10,2)  NOT NULL,
    stock       INT            DEFAULT 0     COMMENT '库存数量，-1表示无限',
    image       VARCHAR(255)   DEFAULT NULL  COMMENT '商品图片OSS URL',
    description VARCHAR(512)   DEFAULT NULL  COMMENT '商品描述',
    status      TINYINT        DEFAULT 1     COMMENT '1=上架 0=下架',
    create_time DATETIME       DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_category (category_id)
) COMMENT '轻食商品';

-- ============================================
-- 3. 用户表（学生 + 管理员）
-- ============================================
CREATE TABLE user (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(32)  NOT NULL UNIQUE,
    password    VARCHAR(64)  NOT NULL,
    name        VARCHAR(32)  NOT NULL,
    gender      TINYINT      DEFAULT NULL  COMMENT '1=男 2=女',
    phone       VARCHAR(20)  DEFAULT NULL,
    address     VARCHAR(255) DEFAULT NULL  COMMENT '默认配送地址',
    role        TINYINT      DEFAULT 1     COMMENT '1=学生 2=管理员',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT '用户表';

-- ============================================
-- 4. 订单主表
-- ============================================
CREATE TABLE `order` (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    order_no      VARCHAR(32)    NOT NULL UNIQUE,
    user_id       INT            NOT NULL,
    pickup_method TINYINT        NOT NULL     COMMENT '1=到店自取 2=配送到地址',
    address       VARCHAR(255)   DEFAULT NULL COMMENT '配送地址，自取时为空',
    total_price   DECIMAL(10,2)  NOT NULL,
    status        TINYINT        DEFAULT 1    COMMENT '1=待接单 2=已接单 3=已完成 4=已取消',
    remark        VARCHAR(255)   DEFAULT NULL COMMENT '订单备注',
    create_time   DATETIME       DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME       DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user (user_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) COMMENT '订单主表';

-- ============================================
-- 5. 订单明细表
-- ============================================
CREATE TABLE order_item (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    order_id     INT            NOT NULL,
    product_id   INT            NOT NULL,
    product_name VARCHAR(64)    NOT NULL COMMENT '商品名称冗余',
    price        DECIMAL(10,2)  NOT NULL COMMENT '下单时单价',
    quantity     INT            NOT NULL COMMENT '数量',
    INDEX idx_order (order_id)
) COMMENT '订单明细';

-- ============================================
-- 6. 操作日志表（管理员操作记录）
-- ============================================
CREATE TABLE operation_log (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    operate_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    info         VARCHAR(512) DEFAULT NULL
) COMMENT '操作日志';

-- ============================================
-- 7. 系统日志表（AOP 自动记录）
-- ============================================
CREATE TABLE system_log (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    operate_user_id INT            DEFAULT NULL,
    operate_time    DATETIME       DEFAULT CURRENT_TIMESTAMP,
    class_name      VARCHAR(255)   DEFAULT NULL,
    method_name     VARCHAR(64)    DEFAULT NULL,
    method_params   VARCHAR(1024)  DEFAULT NULL,
    return_value    VARCHAR(1024)  DEFAULT NULL,
    cost_time       BIGINT         DEFAULT NULL
) COMMENT '系统日志(AOP)';

-- ============================================
-- 种子数据
-- ============================================

-- 默认管理员
INSERT INTO user (username, password, name, role) VALUES
('admin', '123456', '系统管理员', 2);

-- 示例分类
INSERT INTO category (name, sort) VALUES
('沙拉轻食', 1),
('全麦主食', 2),
('鲜榨饮品', 3),
('低卡零食', 4);
