-- ============================================================
-- Cinema Platform - Database Schema Init
-- 12 Business DBs + cinema_seata + cinema_config + cinema_ops
-- Execute once on fresh MySQL instance
-- ============================================================

SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci;

-- ===== SEATA undo_log table =====
CREATE DATABASE IF NOT EXISTS cinema_seata DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinema_seata;
CREATE TABLE IF NOT EXISTS undo_log (
    branch_id BIGINT NOT NULL,
    xid VARCHAR(128) NOT NULL,
    context VARCHAR(128) NOT NULL,
    rollback_info LONGBLOB NOT NULL,
    log_status INT NOT NULL,
    log_created DATETIME NOT NULL,
    log_modified DATETIME NOT NULL,
    PRIMARY KEY (branch_id),
    UNIQUE KEY ux_undo_log (xid, branch_id)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4;

-- ===== cinema_config (Nacos-like shared config storage fallback) =====
CREATE DATABASE IF NOT EXISTS cinema_config DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinema_config;
CREATE TABLE IF NOT EXISTS config_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    data_id VARCHAR(255) NOT NULL,
    group_id VARCHAR(128) NOT NULL DEFAULT 'CINEMA_GROUP',
    content LONGTEXT,
    type VARCHAR(50) DEFAULT 'yaml',
    tenant_id VARCHAR(128) DEFAULT '',
    app_name VARCHAR(128) DEFAULT '',
    md5 VARCHAR(128),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_dataid_group_tenant (data_id, group_id, tenant_id)
) ENGINE=InnoDB;

-- ===== cinema_ops =====
CREATE DATABASE IF NOT EXISTS cinema_ops DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinema_ops;
CREATE TABLE IF NOT EXISTS audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    trace_id VARCHAR(64),
    user_id BIGINT,
    username VARCHAR(64),
    role VARCHAR(32),
    module VARCHAR(64),
    action VARCHAR(64),
    description VARCHAR(512),
    params JSON,
    result VARCHAR(16),
    cost_ms INT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_trace_id (trace_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS emergency_stop_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    operator VARCHAR(64),
    reason VARCHAR(256),
    service_name VARCHAR(64),
    action VARCHAR(32), -- STOP / START / ROLLBACK
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ======== 12 Business DBs ========

-- auth DB
CREATE DATABASE IF NOT EXISTS cinema_auth DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinema_auth;
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    password_hash VARCHAR(128) NOT NULL,
    salt VARCHAR(64),
    role VARCHAR(32) DEFAULT 'ROLE_USER',
    status TINYINT DEFAULT 1 COMMENT '1=正常 0=禁用',
    login_fail_count INT DEFAULT 0,
    locked_until DATETIME,
    last_login_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_code VARCHAR(32) NOT NULL UNIQUE,
    role_name VARCHAR(64) NOT NULL,
    description VARCHAR(256),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sys_permission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    permission_code VARCHAR(64) NOT NULL UNIQUE,
    permission_name VARCHAR(128),
    resource_type VARCHAR(16) COMMENT 'API/MENU/BUTTON',
    resource_path VARCHAR(256)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS sys_role_permission (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    UNIQUE KEY uk_role_perm (role_id, permission_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS refresh_token (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token VARCHAR(256) NOT NULL,
    device_info VARCHAR(256),
    expire_time DATETIME NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_token (token(64))
) ENGINE=InnoDB;

-- user DB
CREATE DATABASE IF NOT EXISTS cinema_user DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinema_user;
CREATE TABLE IF NOT EXISTS user_profile (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cinema_user_id BIGINT UNIQUE COMMENT '关联 auth.sys_user.id',
    nickname VARCHAR(64),
    real_name VARCHAR(64),
    avatar_url VARCHAR(512),
    gender TINYINT DEFAULT 0,
    phone VARCHAR(32),
    email VARCHAR(128),
    birthday DATE,
    points INT DEFAULT 0,
    level TINYINT DEFAULT 1 COMMENT '1=普通会员 2=银卡 3=金卡 4=钻石',
    vip_expire_time DATETIME,
    balance DECIMAL(10,2) DEFAULT 0.00,
    register_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    last_active_time DATETIME,
    INDEX idx_phone (phone),
    INDEX idx_level (level)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS user_points_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    change_amount INT NOT NULL,
    balance_after INT,
    type VARCHAR(16) COMMENT 'EARN/SPEND/EXPIRE',
    business_type VARCHAR(32) COMMENT 'ORDER/PROMOTION/REFUND',
    business_id VARCHAR(64),
    description VARCHAR(256),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_biz (user_id, business_type)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS user_favorite (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    movie_id BIGINT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_movie (user_id, movie_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS user_address (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    receiver_name VARCHAR(64),
    receiver_phone VARCHAR(32),
    address VARCHAR(256),
    is_default TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB;

-- cinema DB
CREATE DATABASE IF NOT EXISTS cinema_cinema DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinema_cinema;
CREATE TABLE IF NOT EXISTS cinema (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cinema_code VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    address VARCHAR(256),
    city VARCHAR(64),
    province VARCHAR(64),
    contact_phone VARCHAR(32),
    description TEXT,
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cinema_hall (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cinema_id BIGINT NOT NULL,
    hall_code VARCHAR(32) NOT NULL,
    hall_name VARCHAR(64) NOT NULL,
    hall_type VARCHAR(32) COMMENT '2D/3D/IMAX/4DX/VIP',
    rows_count INT NOT NULL,
    cols_count INT NOT NULL,
    total_seats INT NOT NULL,
    seat_layout JSON COMMENT '座位颜色分布',
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_cinema_id (cinema_id),
    UNIQUE KEY uk_cinema_hall (cinema_id, hall_code)
) ENGINE=InnoDB;

-- movie DB (4库4表 via ShardingSphere)
CREATE DATABASE IF NOT EXISTS cinema_movie DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinema_movie;
CREATE TABLE IF NOT EXISTS movie (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_code VARCHAR(32) UNIQUE,
    title VARCHAR(128) NOT NULL,
    original_title VARCHAR(128),
    category_id BIGINT,
    director VARCHAR(128),
    actors TEXT COMMENT 'JSON array',
    duration INT COMMENT '分钟',
    release_date DATE,
    poster_url VARCHAR(512),
    trailer_url VARCHAR(512),
    description TEXT,
    language VARCHAR(32),
    region VARCHAR(64),
    age_rating VARCHAR(16),
    rating_avg DECIMAL(3,2) DEFAULT 0.00,
    rating_count INT DEFAULT 0,
    rating_star1 INT DEFAULT 0,
    rating_star2 INT DEFAULT 0,
    rating_star3 INT DEFAULT 0,
    rating_star4 INT DEFAULT 0,
    rating_star5 INT DEFAULT 0,
    sales_count INT DEFAULT 0,
    total_revenue DECIMAL(12,2) DEFAULT 0.00,
    click_count INT DEFAULT 0,
    status TINYINT DEFAULT 1 COMMENT '1=上架 0=下架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_title (title),
    INDEX idx_category (category_id),
    INDEX idx_release_date (release_date)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS movie_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(64) NOT NULL UNIQUE,
    description VARCHAR(256),
    sort_order INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS movie_rating (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    star TINYINT NOT NULL CHECK (star BETWEEN 1 AND 5),
    comment TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_movie_user (movie_id, user_id),
    INDEX idx_movie_id (movie_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS movie_actor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    photo_url VARCHAR(512),
    description TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS movie_movie_actor (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id BIGINT NOT NULL,
    actor_id BIGINT NOT NULL,
    role_name VARCHAR(128),
    sort_order INT DEFAULT 0,
    UNIQUE KEY uk_movie_actor (movie_id, actor_id)
) ENGINE=InnoDB;

-- screening DB
CREATE DATABASE IF NOT EXISTS cinema_screening DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinema_screening;
CREATE TABLE IF NOT EXISTS screening (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cinema_id BIGINT NOT NULL,
    hall_id BIGINT NOT NULL,
    movie_id BIGINT NOT NULL,
    title VARCHAR(128),
    show_date DATE NOT NULL,
    show_start_time TIME NOT NULL,
    show_end_time TIME NOT NULL,
    duration INT COMMENT '分钟',
    base_price DECIMAL(10,2) NOT NULL,
    discount_rate DECIMAL(5,2) DEFAULT 100.00,
    final_price DECIMAL(10,2),
    hall_type VARCHAR(32),
    total_seats INT,
    sold_seats INT DEFAULT 0,
    available_seats INT DEFAULT 0,
    sold_seat_codes TEXT COMMENT 'JSON array ["A1","A2"...]',
    status VARCHAR(32) DEFAULT 'DRAFT' COMMENT 'DRAFT/PUBLISHED/ON_SALE/SOLD_OUT/FINISHED/CANCELLED',
    publish_time DATETIME,
    start_time DATETIME,
    finish_time DATETIME,
    cancel_reason VARCHAR(256),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_cinema_hall_date (cinema_id, hall_id, show_date),
    INDEX idx_movie (movie_id),
    INDEX idx_status (status),
    INDEX idx_show_date (show_date)
) ENGINE=InnoDB;

-- order DB (4库16表 via ShardingSphere, orderId hash)
CREATE DATABASE IF NOT EXISTS cinema_order DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinema_order;
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '雪花ID',
    user_id BIGINT NOT NULL,
    movie_id BIGINT NOT NULL,
    screening_id BIGINT NOT NULL,
    cinema_id BIGINT NOT NULL,
    hall_id BIGINT NOT NULL,
    hall_name VARCHAR(64),
    movie_title VARCHAR(128),
    show_date DATE,
    show_time TIME,
    seat_codes VARCHAR(256) COMMENT 'A1,A2,B3...',
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2),
    total_amount DECIMAL(10,2) NOT NULL,
    discount_amount DECIMAL(10,2) DEFAULT 0.00,
    pay_amount DECIMAL(10,2) NOT NULL,
    pay_type VARCHAR(16) COMMENT 'ALIPAY/WECHAT/BALANCE/POINTS',
    pay_status VARCHAR(16) DEFAULT 'UNPAID',
    payment_no VARCHAR(64),
    ticket_status VARCHAR(16) DEFAULT 'UNISSUED',
    refund_status VARCHAR(16) DEFAULT 'NONE',
    refund_amount DECIMAL(10,2) DEFAULT 0.00,
    order_status VARCHAR(32) DEFAULT 'PENDING' COMMENT 'PENDING/PAID/TICKETED/REFUNDED/EXPIRED',
    expire_time DATETIME,
    paid_time DATETIME,
    ticketed_time DATETIME,
    refunded_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_screening (screening_id),
    INDEX idx_order_status (order_status),
    INDEX idx_expire_time (expire_time)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS order_state_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    from_status VARCHAR(32),
    to_status VARCHAR(32),
    operator VARCHAR(64),
    reason VARCHAR(256),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB;

-- payment DB
CREATE DATABASE IF NOT EXISTS cinema_payment DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinema_payment;
CREATE TABLE IF NOT EXISTS payment_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_no VARCHAR(64) NOT NULL UNIQUE,
    order_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    channel VARCHAR(16) COMMENT 'ALIPAY/WECHAT',
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(16) COMMENT 'PENDING/SUCCESS/FAILED/REFUNDED',
    trade_no VARCHAR(64) COMMENT '第三方交易号',
    callback_time DATETIME,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id),
    INDEX idx_payment_no (payment_no)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS refund_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    refund_no VARCHAR(64) NOT NULL UNIQUE,
    payment_no VARCHAR(64) NOT NULL,
    order_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    reason VARCHAR(256),
    status VARCHAR(16) COMMENT 'PENDING/SUCCESS/FAILED',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_payment_no (payment_no)
) ENGINE=InnoDB;

-- ticket DB
CREATE DATABASE IF NOT EXISTS cinema_ticket DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinema_ticket;
CREATE TABLE IF NOT EXISTS ticket (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_no VARCHAR(32) NOT NULL UNIQUE,
    order_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    screening_id BIGINT NOT NULL,
    movie_title VARCHAR(128),
    cinema_name VARCHAR(128),
    hall_name VARCHAR(64),
    show_date DATE,
    show_time TIME,
    seat_code VARCHAR(16) NOT NULL,
    qr_code VARCHAR(256),
    issue_time DATETIME,
    verify_time DATETIME,
    verify_code VARCHAR(32),
    ticket_status VARCHAR(16) DEFAULT 'ISSUED' COMMENT 'ISSUED/USED/REVOKED/REFUNDED',
    price DECIMAL(10,2),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id),
    INDEX idx_user_id (user_id),
    INDEX idx_screening (screening_id),
    INDEX idx_ticket_no (ticket_no(16))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ticket_qr_verify_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id BIGINT NOT NULL,
    verifier VARCHAR(64),
    verify_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    result VARCHAR(16) COMMENT 'PASS/FAIL',
    fail_reason VARCHAR(256)
) ENGINE=InnoDB;

-- notification DB
CREATE DATABASE IF NOT EXISTS cinema_notification DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinema_notification;
CREATE TABLE IF NOT EXISTS notification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    channel VARCHAR(16) COMMENT 'SMS/EMAIL/WEBSITE/WECHAT',
    template_id VARCHAR(64),
    title VARCHAR(128),
    content TEXT,
    status VARCHAR(16) DEFAULT 'PENDING' COMMENT 'PENDING/SUCCESS/FAILED',
    retry_count INT DEFAULT 0,
    max_retry INT DEFAULT 3,
    fail_reason VARCHAR(256),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id),
    INDEX idx_status (status)
) ENGINE=InnoDB;

-- search (ES, no local DB needed - clickhouse for aggregate)
-- ops DB = cinema_ops already created above

-- ============================================
-- INITIAL SEED DATA
-- ============================================
USE cinema_auth;
INSERT INTO sys_user (username, password_hash, salt, role) VALUES 
('admin', '$2a$10$CinemaAdminExampleHash', 'salt_admin', 'ROLE_ADMIN');

USE cinema_user;
INSERT INTO user_profile (cinema_user_id, nickname, level) VALUES 
(1, '影院管理员', 4);

USE cinema_movie;
INSERT INTO movie_category (name, sort_order) VALUES 
('动作片', 1), ('爱情片', 2), ('科幻片', 3), ('喜剧片', 4), ('动漫片', 5), ('悬疑片', 6);
