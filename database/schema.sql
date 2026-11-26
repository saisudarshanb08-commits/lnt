-- =====================================================================
-- Logistics Shipment and Delivery Tracking System
-- Domain: Logistics / Transportation
-- Database: MySQL 8.0+ (InnoDB)
-- =====================================================================

DROP DATABASE IF EXISTS logistics_db;
CREATE DATABASE logistics_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE logistics_db;

-- ---------------------------------------------------------------------
-- Table 1: Customer Master
-- ---------------------------------------------------------------------
CREATE TABLE customers (
    customer_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100) NOT NULL,
    customer_type VARCHAR(30) NOT NULL DEFAULT 'CORPORATE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_customer_type CHECK (customer_type IN ('CORPORATE', 'RETAIL', 'WHOLESALE', 'GOVERNMENT'))
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table 2: Driver Master
-- ---------------------------------------------------------------------
CREATE TABLE drivers (
    driver_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    driver_code VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    licence_number VARCHAR(50) NOT NULL UNIQUE,
    availability_status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_driver_status CHECK (availability_status IN ('AVAILABLE', 'ON_DUTY', 'INACTIVE'))
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table 3: Hub Directory
-- ---------------------------------------------------------------------
CREATE TABLE hubs (
    hub_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    hub_code VARCHAR(30) NOT NULL UNIQUE,
    hub_name VARCHAR(100) NOT NULL,
    city VARCHAR(60) NOT NULL,
    address VARCHAR(255) NOT NULL,
    contact_number VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table 4: Shipment Transactions
-- Address fields stored on the shipment to keep exactly five entities
-- ---------------------------------------------------------------------
CREATE TABLE shipments (
    shipment_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tracking_number VARCHAR(40) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    driver_id BIGINT NULL,
    origin_hub_id BIGINT NOT NULL,
    destination_address VARCHAR(255) NOT NULL,
    destination_city VARCHAR(60) NOT NULL,
    created_date DATE NOT NULL,
    expected_delivery_date DATE NOT NULL,
    shipment_status VARCHAR(30) NOT NULL DEFAULT 'BOOKED',
    weight DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_shipment_customer FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE RESTRICT,
    CONSTRAINT fk_shipment_driver FOREIGN KEY (driver_id) REFERENCES drivers(driver_id) ON DELETE SET NULL,
    CONSTRAINT fk_shipment_origin_hub FOREIGN KEY (origin_hub_id) REFERENCES hubs(hub_id) ON DELETE RESTRICT,
    CONSTRAINT chk_shipment_status CHECK (shipment_status IN ('BOOKED', 'PICKED_UP', 'IN_TRANSIT', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED')),
    CONSTRAINT chk_shipment_dates CHECK (expected_delivery_date >= created_date),
    CONSTRAINT chk_shipment_weight CHECK (weight > 0)
) ENGINE=InnoDB;

-- ---------------------------------------------------------------------
-- Table 5: Tracking Events (Append-only milestone timeline)
-- ---------------------------------------------------------------------
CREATE TABLE tracking_events (
    event_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shipment_id BIGINT NOT NULL,
    event_date_time DATETIME NOT NULL,
    event_status VARCHAR(30) NOT NULL,
    hub_id BIGINT NULL,
    remarks VARCHAR(255) NOT NULL,
    updated_by VARCHAR(80) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_event_shipment FOREIGN KEY (shipment_id) REFERENCES shipments(shipment_id) ON DELETE RESTRICT,
    CONSTRAINT fk_event_hub FOREIGN KEY (hub_id) REFERENCES hubs(hub_id) ON DELETE SET NULL,
    CONSTRAINT chk_event_status CHECK (event_status IN ('BOOKED', 'PICKED_UP', 'IN_TRANSIT', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED'))
) ENGINE=InnoDB;

-- Indexes for performance
CREATE INDEX idx_shipments_tracking ON shipments(tracking_number);
CREATE INDEX idx_shipments_status ON shipments(shipment_status);
CREATE INDEX idx_shipments_expected_date ON shipments(expected_delivery_date);
CREATE INDEX idx_events_shipment_id ON tracking_events(shipment_id);
CREATE INDEX idx_events_date_time ON tracking_events(event_date_time);
