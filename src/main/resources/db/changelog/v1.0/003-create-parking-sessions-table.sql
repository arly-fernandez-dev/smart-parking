--liquibase formatted sql

--changeset smartpark:003-create-parking-sessions-table
CREATE TABLE parking_sessions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    license_plate VARCHAR(20) NOT NULL,
    user_id BIGINT,
    parking_spot_id BIGINT,
    requires_electric_charger BOOLEAN DEFAULT FALSE NOT NULL,
    entry_datetime TIMESTAMP NOT NULL,
    exit_datetime TIMESTAMP,
    total_amount DECIMAL(10,2),
    electric_charge_fee DECIMAL(10,2) DEFAULT 0.00 NOT NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE' NOT NULL,
    observations TEXT,
    -- Audit fields
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    created_by VARCHAR(100) DEFAULT 'SYSTEM' NOT NULL,
    updated_by VARCHAR(100) DEFAULT 'SYSTEM' NOT NULL,
    -- Foreign Keys
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (parking_spot_id) REFERENCES parking_spots(id)
);

-- Indexes for performance
CREATE INDEX idx_license_plate ON parking_sessions(license_plate);
CREATE INDEX idx_status ON parking_sessions(status);
CREATE INDEX idx_entry_datetime ON parking_sessions(entry_datetime);