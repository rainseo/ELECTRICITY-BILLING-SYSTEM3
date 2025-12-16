-- =====================================================
-- DATABASE
-- =====================================================
CREATE DATABASE IF NOT EXISTS new_billing_system;
USE new_billing_system;

-- =====================================================
-- ADMIN TABLE (LoginPage.java)
-- =====================================================
CREATE TABLE IF NOT EXISTS admin (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL
);

-- Default admin account
INSERT INTO admin (username, password)
VALUES ('admin', '12345')
ON DUPLICATE KEY UPDATE password = '12345';

-- Test credentials:
-- Username: admin
-- Password: 12345


-- =====================================================
-- CUSTOMERS TABLE (FINAL VERSION)
-- =====================================================
CREATE TABLE IF NOT EXISTS customers (
    customer_id VARCHAR(10) PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    address VARCHAR(255) NOT NULL,
    phone_number VARCHAR(15) NOT NULL,

    previous_reading INT NOT NULL DEFAULT 0,
    current_reading INT NOT NULL DEFAULT 0,
    units_consumed INT NOT NULL,

    total_bill DOUBLE NOT NULL,

    payment_status VARCHAR(10) NOT NULL DEFAULT 'UNPAID',
    bill_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    payment_date TIMESTAMP NULL
);

-- =====================================================
-- SAMPLE DATA (FOR TESTING)
-- =====================================================
INSERT INTO customers (
    customer_id,
    customer_name,
    address,
    phone_number,
    previous_reading,
    current_reading,
    units_consumed,
    total_bill,
    payment_status,
    bill_date,
    payment_date
) VALUES
('C0001', 'Juan Dela Cruz', 'Manila City', '09171234567', 100, 220, 120, 1070.00, 'UNPAID', NOW(), NULL),
('C0002', 'Maria Santos', 'Quezon City', '09981234567', 200, 280, 80, 730.00, 'PAID', NOW(), NOW()),
('C0003', 'Pedro Reyes', 'Cebu City', '09162345678', 50, 200, 150, 1325.00, 'UNPAID', NOW(), NULL),
('C0004', 'Ana Lopez', 'Davao City', '09271234567', 300, 360, 60, 560.00, 'PAID', NOW(), NOW()),
('C0005', 'Carlos Mendoza', 'Baguio City', '09391234567', 400, 495, 95, 857.50, 'UNPAID', NOW(), NULL);

-- =====================================================
-- QUICK CHECKS
-- =====================================================
DESCRIBE admin;
DESCRIBE customers;
