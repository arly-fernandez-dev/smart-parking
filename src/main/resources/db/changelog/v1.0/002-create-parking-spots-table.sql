--liquibase formatted sql

--changeset smartpark:002-create-parking-spots-table
CREATE TABLE parking_spots (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    spot_number INTEGER NOT NULL UNIQUE,
    has_electric_charger BOOLEAN DEFAULT FALSE NOT NULL,
    is_occupied BOOLEAN DEFAULT FALSE NOT NULL,
    -- Audit fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_by VARCHAR(100) DEFAULT 'SYSTEM' NOT NULL
);