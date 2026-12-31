CREATE TABLE IF NOT EXISTS ss_user (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id VARCHAR(36) NOT NULL,
    username VARCHAR(32) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    display_name VARCHAR(40) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    role TINYINT NOT NULL DEFAULT 0 COMMENT '0-普通用户 1-管理员',
    account_status TINYINT NOT NULL DEFAULT 0 COMMENT '0-正常 1-停用',
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_id (user_id),
    UNIQUE KEY uk_username (username),
    KEY idx_account_status (account_status)
);

CREATE TABLE IF NOT EXISTS ss_product (
    id BIGINT NOT NULL AUTO_INCREMENT,
    product_id VARCHAR(36) NOT NULL,
    seller_id VARCHAR(36) NOT NULL,
    request_id VARCHAR(36) NOT NULL,
    request_fingerprint CHAR(64) NOT NULL,
    title VARCHAR(80) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    category VARCHAR(24) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    product_condition VARCHAR(16) NOT NULL,
    pickup_location VARCHAR(120) NOT NULL,
    product_status TINYINT NOT NULL DEFAULT 0 COMMENT '0-在售 1-已售 2-已下架 3-订单占用',
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_product_id (product_id),
    UNIQUE KEY uk_product_seller_request (seller_id, request_id),
    KEY idx_category_status_time (category, product_status, create_time),
    KEY idx_seller_status (seller_id, product_status)
);

CREATE TABLE IF NOT EXISTS ss_product_image (
    id BIGINT NOT NULL AUTO_INCREMENT,
    image_id VARCHAR(36) NOT NULL,
    product_id VARCHAR(36) NOT NULL,
    relative_path VARCHAR(255) NOT NULL,
    sort_no TINYINT NOT NULL DEFAULT 0,
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_image_id (image_id),
    KEY idx_product_sort (product_id, sort_no)
);

CREATE TABLE IF NOT EXISTS ss_order (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id VARCHAR(36) NOT NULL,
    product_id VARCHAR(36) NOT NULL,
    buyer_id VARCHAR(36) NOT NULL,
    seller_id VARCHAR(36) NOT NULL,
    product_price DECIMAL(10,2) NOT NULL,
    contact_name VARCHAR(40) NOT NULL,
    contact_phone VARCHAR(20) NOT NULL,
    note VARCHAR(500) NOT NULL DEFAULT '',
    request_id VARCHAR(36) NOT NULL,
    request_fingerprint CHAR(64) NOT NULL,
    order_status TINYINT NOT NULL DEFAULT 0 COMMENT '0-待确认 1-已确认 2-已完成 3-已取消',
    cancel_reason VARCHAR(32) NOT NULL DEFAULT '',
    is_deleted TINYINT(1) NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_id (order_id),
    UNIQUE KEY uk_order_buyer_request (buyer_id, request_id),
    KEY idx_buyer_status_time (buyer_id, order_status, create_time),
    KEY idx_seller_status_time (seller_id, order_status, create_time),
    KEY idx_product_status (product_id, order_status)
);
