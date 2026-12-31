DROP TABLE IF EXISTS ss_user;
DROP TABLE IF EXISTS ss_product_image;
DROP TABLE IF EXISTS ss_product;
DROP TABLE IF EXISTS ss_order;
CREATE TABLE ss_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL UNIQUE,
    username VARCHAR(32) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    display_name VARCHAR(40) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    role TINYINT NOT NULL DEFAULT 0,
    account_status TINYINT NOT NULL DEFAULT 0,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE ss_product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id VARCHAR(36) NOT NULL UNIQUE,
    seller_id VARCHAR(36) NOT NULL,
    request_id VARCHAR(36) NOT NULL,
    request_fingerprint CHAR(64) NOT NULL,
    title VARCHAR(80) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    category VARCHAR(24) NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    product_condition VARCHAR(16) NOT NULL,
    pickup_location VARCHAR(120) NOT NULL,
    product_status TINYINT NOT NULL DEFAULT 0,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uk_product_seller_request UNIQUE (seller_id, request_id),
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE TABLE ss_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id VARCHAR(36) NOT NULL UNIQUE,
    product_id VARCHAR(36) NOT NULL,
    buyer_id VARCHAR(36) NOT NULL,
    seller_id VARCHAR(36) NOT NULL,
    product_price DECIMAL(10,2) NOT NULL,
    contact_name VARCHAR(40) NOT NULL,
    contact_phone VARCHAR(20) NOT NULL,
    note VARCHAR(500) NOT NULL DEFAULT '',
    request_id VARCHAR(36) NOT NULL,
    request_fingerprint CHAR(64) NOT NULL,
    order_status TINYINT NOT NULL DEFAULT 0,
    cancel_reason VARCHAR(32) NOT NULL DEFAULT '',
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_order_buyer_request UNIQUE (buyer_id, request_id)
);
CREATE TABLE ss_product_image (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    image_id VARCHAR(36) NOT NULL UNIQUE,
    product_id VARCHAR(36) NOT NULL,
    relative_path VARCHAR(255) NOT NULL,
    sort_no TINYINT NOT NULL DEFAULT 0,
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    create_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
