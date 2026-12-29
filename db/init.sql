-- =====================================================================
-- 校园二手交易平台（管理员后台）建库脚本
-- 执行：mysql -u root -p --default-character-set=utf8mb4 < db/init.sql
-- 说明：本脚本只建库建表，初始化数据见 db/data.sql
-- =====================================================================

DROP DATABASE IF EXISTS javaee_cd_2026_24110741082;
CREATE DATABASE javaee_cd_2026_24110741082 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE javaee_cd_2026_24110741082;

-- 管理员表
CREATE TABLE admin (
  id INT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  real_name VARCHAR(50),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 商品表：status 0待审核 1已通过 2已驳回 3已下架
CREATE TABLE goods (
  id INT PRIMARY KEY AUTO_INCREMENT,
  title VARCHAR(120) NOT NULL,
  description VARCHAR(500),
  price DECIMAL(10,2) NOT NULL,
  category VARCHAR(30),
  image VARCHAR(200),
  seller_id INT NOT NULL,
  seller_name VARCHAR(50),
  status TINYINT NOT NULL DEFAULT 0,
  audit_reason VARCHAR(200),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  audit_time DATETIME NULL,
  KEY idx_status (status)
) ENGINE=InnoDB;

-- 订单表（order 为 MySQL 保留字，建表与查询均需加反引号）
-- 外键策略：order/report 与 goods 之间为"逻辑外键"，不建物理 FK 约束；
--           卖家/买家/举报人是平台外部用户，本系统不建 user 表，只存 id + 名称快照。
--           取舍理由见 docs/设计/数据库设计说明书.md 第五节"设计取舍"。
CREATE TABLE `order` (
  id INT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(40) NOT NULL,
  goods_id INT NOT NULL,
  goods_title VARCHAR(120),
  buyer_id INT NOT NULL,
  buyer_name VARCHAR(50),
  seller_id INT NOT NULL,
  seller_name VARCHAR(50),
  price DECIMAL(10,2) NOT NULL,
  status TINYINT NOT NULL DEFAULT 0,
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 举报表：status 0待处理 1已核实 2已驳回
CREATE TABLE report (
  id INT PRIMARY KEY AUTO_INCREMENT,
  goods_id INT NOT NULL,
  goods_title VARCHAR(120),
  reporter_id INT NOT NULL,
  reporter_name VARCHAR(50),
  reason VARCHAR(100),
  detail VARCHAR(500),
  status TINYINT NOT NULL DEFAULT 0,
  handle_result VARCHAR(200),
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  handle_time DATETIME NULL
) ENGINE=InnoDB;
