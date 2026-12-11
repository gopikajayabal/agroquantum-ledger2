-- ============================================================================
-- AGROQUANTUM LEDGER — REFERENCE SCHEMA (MySQL 8)
-- ============================================================================
-- NOTE: With `spring.jpa.hibernate.ddl-auto=update` (see application.properties),
-- Hibernate creates and evolves all of these tables automatically on startup.
-- You do NOT need to run this file by hand. It is provided for documentation,
-- code review, and for teams that prefer to manage schema migrations manually
-- (e.g. via Flyway/Liquibase) instead of Hibernate auto-DDL in production.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS agroquantum_ledger CHARACTER SET utf8mb4;
USE agroquantum_ledger;

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    uuid VARCHAR(36) NOT NULL UNIQUE,
    full_name VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    mobile_number VARCHAR(20) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    organization VARCHAR(255),
    address VARCHAR(255),
    state VARCHAR(100),
    district VARCHAR(100),
    country VARCHAR(100),
    postal_code VARCHAR(20),
    government_id VARCHAR(100),
    profile_photo_path VARCHAR(500),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    approved BOOLEAN NOT NULL DEFAULT TRUE,
    email_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME,
    updated_at DATETIME
);

CREATE TABLE mlkem_keys (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    public_key_base64 LONGTEXT NOT NULL,
    private_key_base64 LONGTEXT NOT NULL,
    algorithm VARCHAR(30) DEFAULT 'ML-KEM-768',
    created_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE mldsa_keys (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    public_key_base64 LONGTEXT NOT NULL,
    private_key_base64 LONGTEXT NOT NULL,
    algorithm VARCHAR(30) DEFAULT 'ML-DSA-65',
    created_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE farms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    farmer_id BIGINT NOT NULL,
    farm_name VARCHAR(255) NOT NULL,
    farm_location VARCHAR(255),
    state VARCHAR(100),
    district VARCHAR(100),
    area_in_acres DOUBLE,
    soil_type VARCHAR(100),
    irrigation_source VARCHAR(100),
    farm_registration_number VARCHAR(100),
    created_at DATETIME,
    FOREIGN KEY (farmer_id) REFERENCES users(id)
);

CREATE TABLE crops (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    farm_id BIGINT NOT NULL,
    crop_name VARCHAR(150),
    crop_variety VARCHAR(150),
    seed_type VARCHAR(150),
    seed_source VARCHAR(150),
    sowing_date DATE,
    expected_harvest_date DATE,
    fertilizer_details TEXT,
    pesticide_details TEXT,
    irrigation_details TEXT,
    cultivation_method VARCHAR(50),
    created_at DATETIME,
    FOREIGN KEY (farm_id) REFERENCES farms(id)
);

CREATE TABLE harvests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    crop_id BIGINT NOT NULL,
    batch_number VARCHAR(100) UNIQUE,
    harvest_date DATE,
    quantity_kg DOUBLE,
    quality_grade VARCHAR(20),
    quality_certificate_path VARCHAR(500),
    harvest_image_path VARCHAR(500),
    storage_details TEXT,
    storage_location VARCHAR(255),
    qr_code_image_path VARCHAR(500),
    created_at DATETIME,
    FOREIGN KEY (crop_id) REFERENCES crops(id)
);

CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_code VARCHAR(64) NOT NULL UNIQUE,
    harvest_id BIGINT NOT NULL,
    current_stage VARCHAR(20) NOT NULL DEFAULT 'HARVESTED',
    current_holder_email VARCHAR(150),
    price DOUBLE,
    available BOOLEAN,
    qr_code_image_path VARCHAR(500),
    created_at DATETIME,
    FOREIGN KEY (harvest_id) REFERENCES harvests(id)
);

CREATE TABLE product_purchase_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    farmer_id BIGINT NOT NULL,
    distributor_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    requested_at DATETIME,
    resolved_at DATETIME,
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (farmer_id) REFERENCES users(id),
    FOREIGN KEY (distributor_id) REFERENCES users(id)
);

CREATE TABLE processing (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    processor_id BIGINT NOT NULL,
    cleaning_done BOOLEAN,
    sorting_done BOOLEAN,
    packaging_type VARCHAR(150),
    quality_test_result VARCHAR(255),
    expiry_date DATE,
    storage_information TEXT,
    created_at DATETIME,
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (processor_id) REFERENCES users(id)
);

CREATE TABLE transportation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    distributor_id BIGINT NOT NULL,
    retailer_id BIGINT,
    vehicle_number VARCHAR(50),
    driver_name VARCHAR(150),
    driver_contact VARCHAR(50),
    gps_coordinates VARCHAR(100),
    shipping_date DATE,
    destination VARCHAR(255),
    warehouse VARCHAR(255),
    delivery_status VARCHAR(30) DEFAULT 'IN_TRANSIT',
    delivery_proof_path VARCHAR(500),
    created_at DATETIME,
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (distributor_id) REFERENCES users(id),
    FOREIGN KEY (retailer_id) REFERENCES users(id)
);

CREATE TABLE retail_inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    retailer_id BIGINT NOT NULL,
    selling_price DOUBLE,
    stock_quantity INT,
    shelf_location VARCHAR(150),
    created_at DATETIME,
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (retailer_id) REFERENCES users(id)
);

CREATE TABLE retail_sale_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    inventory_id BIGINT,
    retailer_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    selling_price DOUBLE NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    requested_at DATETIME,
    resolved_at DATETIME,
    FOREIGN KEY (product_id) REFERENCES products(id),
    FOREIGN KEY (inventory_id) REFERENCES retail_inventory(id),
    FOREIGN KEY (retailer_id) REFERENCES users(id),
    FOREIGN KEY (customer_id) REFERENCES users(id)
);

CREATE TABLE feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    rating INT,
    comment TEXT,
    created_at DATETIME,
    FOREIGN KEY (customer_id) REFERENCES users(id),
    FOREIGN KEY (product_id) REFERENCES products(id)
);

CREATE TABLE blockchain_blocks (
    block_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    timestamp DATETIME NOT NULL,
    previous_hash VARCHAR(128) NOT NULL,
    current_hash VARCHAR(128) NOT NULL,
    product_code VARCHAR(64),
    batch_number VARCHAR(100),
    user_id BIGINT NOT NULL,
    user_role VARCHAR(20) NOT NULL,
    transaction_type VARCHAR(40) NOT NULL,
    transaction_data LONGTEXT NOT NULL,
    sha256_hash VARCHAR(128) NOT NULL,
    digital_signature LONGTEXT NOT NULL,
    public_key LONGTEXT NOT NULL,
    nonce BIGINT NOT NULL,
    status VARCHAR(20) DEFAULT 'VALID',
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    block_id BIGINT,
    initiator_id BIGINT NOT NULL,
    product_code VARCHAR(64),
    transaction_type VARCHAR(40),
    description VARCHAR(500),
    created_at DATETIME,
    FOREIGN KEY (block_id) REFERENCES blockchain_blocks(block_id),
    FOREIGN KEY (initiator_id) REFERENCES users(id)
);

CREATE TABLE audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_email VARCHAR(150),
    action VARCHAR(100),
    entity_type VARCHAR(100),
    entity_id VARCHAR(100),
    ip_address VARCHAR(50),
    details VARCHAR(1000),
    created_at DATETIME
);

CREATE TABLE notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recipient_id BIGINT NOT NULL,
    title VARCHAR(255),
    message VARCHAR(1000),
    type VARCHAR(20) DEFAULT 'INFO',
    is_read BOOLEAN DEFAULT FALSE,
    created_at DATETIME,
    FOREIGN KEY (recipient_id) REFERENCES users(id)
);
