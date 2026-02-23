-- liquibase formatted sql
-- changeset smartpark:005-insert-initial-users

-- Insert users with allowed occupations
INSERT INTO users (first_name, last_name, phone_number, email, license_plate, occupation, created_by, updated_by)
VALUES
    ('Carlos', 'García', '+34600111222', 'carlos.garcia@iberia.com', 'ABC1234', 'MANAGER', 'SYSTEM', 'SYSTEM'),
    ('María', 'López', '+34600222333', 'maria.lopez@iberia.com', 'DEF5678', 'ADMINISTRATIVE', 'SYSTEM', 'SYSTEM'),
    ('Juan', 'Martínez', '+34600333444', 'juan.martinez@iberia.com', 'GHI9012', 'ANALYST', 'SYSTEM', 'SYSTEM'),
    ('Ana', 'Fernández', '+34600444555', 'ana.fernandez@iberia.com', 'JKL3456', 'MANAGER', 'SYSTEM', 'SYSTEM');

-- Insert users with non-allowed occupations (for testing access denial)
INSERT INTO users (first_name, last_name, phone_number, email, license_plate, occupation, created_by, updated_by)
VALUES
    ('Pedro', 'Sánchez', '+34600555666', 'pedro.sanchez@iberia.com', 'MNO7890', 'PILOT', 'SYSTEM', 'SYSTEM'),
    ('Laura', 'Rodríguez', '+34600666777', 'laura.rodriguez@iberia.com', 'PQR1234', 'CREW', 'SYSTEM', 'SYSTEM');
