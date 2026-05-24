-- ═══════════════════════════════════════════════
--   PHARMACY MANAGEMENT SYSTEM — DATABASE SCHEMA
--   Database  : pharmacy_db
--   Version   : 1.0
-- ═══════════════════════════════════════════════

-- Create and select database
DROP DATABASE IF EXISTS pharmacy_db;
CREATE DATABASE pharmacy_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE pharmacy_db;

-- ─────────────────────────────────────────────
-- TABLE 1 : users
-- ─────────────────────────────────────────────
CREATE TABLE users (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    username    VARCHAR(50)     NOT NULL UNIQUE,
    password    VARCHAR(255)    NOT NULL,
    role        VARCHAR(20)     NOT NULL,
    email       VARCHAR(100),
    enabled     TINYINT(1)      NOT NULL DEFAULT 1,
    created_at  TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

-- ─────────────────────────────────────────────
-- TABLE 2 : categories
-- ─────────────────────────────────────────────
CREATE TABLE categories (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100)    NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at  TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

-- ─────────────────────────────────────────────
-- TABLE 3 : suppliers
-- ─────────────────────────────────────────────
CREATE TABLE suppliers (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    name            VARCHAR(150)    NOT NULL,
    contact_number  VARCHAR(20),
    email           VARCHAR(100),
    address         TEXT,
    created_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

-- ─────────────────────────────────────────────
-- TABLE 4 : medicines
-- ─────────────────────────────────────────────
CREATE TABLE medicines (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    name            VARCHAR(150)    NOT NULL,
    manufacturer    VARCHAR(150),
    price           DOUBLE          NOT NULL DEFAULT 0.0,
    quantity        INT             NOT NULL DEFAULT 0,
    reorder_level   INT             NOT NULL DEFAULT 10,
    expiry_date     DATE,
    category_id     BIGINT,
    supplier_id     BIGINT,
    created_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_medicine_category
        FOREIGN KEY (category_id)
        REFERENCES categories(id)
        ON DELETE SET NULL,
    CONSTRAINT fk_medicine_supplier
        FOREIGN KEY (supplier_id)
        REFERENCES suppliers(id)
        ON DELETE SET NULL
);

-- ─────────────────────────────────────────────
-- TABLE 5 : customers
-- ─────────────────────────────────────────────
CREATE TABLE customers (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    name            VARCHAR(150),
    contact_number  VARCHAR(20),
    email           VARCHAR(100),
    address         TEXT,
    created_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

-- ─────────────────────────────────────────────
-- TABLE 6 : sales
-- ─────────────────────────────────────────────
CREATE TABLE sales (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    customer_id     BIGINT,
    sale_date       DATETIME        DEFAULT CURRENT_TIMESTAMP,
    total_amount    DOUBLE          NOT NULL DEFAULT 0.0,
    payment_mode    VARCHAR(20)     NOT NULL DEFAULT 'CASH',
    created_at      TIMESTAMP       DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_sale_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(id)
        ON DELETE SET NULL
);

-- ─────────────────────────────────────────────
-- TABLE 7 : sale_items
-- ─────────────────────────────────────────────
CREATE TABLE sale_items (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    sale_id         BIGINT          NOT NULL,
    medicine_id     BIGINT,
    quantity        INT             NOT NULL DEFAULT 1,
    unit_price      DOUBLE          NOT NULL DEFAULT 0.0,
    subtotal        DOUBLE          NOT NULL DEFAULT 0.0,
    PRIMARY KEY (id),
    CONSTRAINT fk_saleitem_sale
        FOREIGN KEY (sale_id)
        REFERENCES sales(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_saleitem_medicine
        FOREIGN KEY (medicine_id)
        REFERENCES medicines(id)
        ON DELETE SET NULL
);

-- ═══════════════════════════════════════════════
--   SAMPLE DATA
-- ═══════════════════════════════════════════════

-- ─────────────────────────────────────────────
-- USERS
-- Password for all users is : admin123
-- BCrypt hash of admin123
-- ─────────────────────────────────────────────
INSERT INTO users (username, password, role, email, enabled) VALUES
(
    'admin',
    '$2a$10$Ndk3WuCMHb5T1D5bjBEoNuGpAtDwkMPqoYGnBMm3vSsHBbFBMNKSi',
    'ADMIN',
    'admin@pharmacare.com',
    1
),
(
    'pharmacist',
    '$2a$10$Ndk3WuCMHb5T1D5bjBEoNuGpAtDwkMPqoYGnBMm3vSsHBbFBMNKSi',
    'PHARMACIST',
    'pharmacist@pharmacare.com',
    1
),
(
    'cashier',
    '$2a$10$Ndk3WuCMHb5T1D5bjBEoNuGpAtDwkMPqoYGnBMm3vSsHBbFBMNKSi',
    'CASHIER',
    'cashier@pharmacare.com',
    1
);

-- ─────────────────────────────────────────────
-- CATEGORIES
-- ─────────────────────────────────────────────
INSERT INTO categories (name, description) VALUES
('Tablets',         'Oral solid dosage form medicines'),
('Capsules',        'Gelatin encased medicines'),
('Syrups',          'Liquid oral medicines'),
('Injections',      'Injectable sterile medicines'),
('Topical Creams',  'Skin application medicines'),
('Eye Drops',       'Ophthalmic liquid medicines'),
('Ear Drops',       'Otic liquid medicines'),
('Nasal Sprays',    'Nasal administration medicines'),
('Inhalers',        'Respiratory medicines'),
('Vitamins',        'Nutritional supplements');

-- ─────────────────────────────────────────────
-- SUPPLIERS
-- ─────────────────────────────────────────────
INSERT INTO suppliers (name, contact_number, email, address) VALUES
(
    'Sun Pharma Distributors',
    '9876543210',
    'contact@sunpharma.com',
    '12, Industrial Area, Mumbai, Maharashtra - 400001'
),
(
    'Cipla Medical Supplies',
    '9123456789',
    'supply@cipla.com',
    '45, MG Road, Bengaluru, Karnataka - 560001'
),
(
    'Dr. Reddy Labs',
    '9988776655',
    'orders@drreddys.com',
    '8-2-337, Banjara Hills, Hyderabad, Telangana - 500034'
),
(
    'Aurobindo Pharma',
    '9871234567',
    'sales@aurobindo.com',
    'Plot No. 2, Maitrivihar, Ameerpet, Hyderabad - 500038'
),
(
    'Mankind Pharma',
    '9765432100',
    'info@mankindpharma.com',
    '208, Okhla Industrial Estate, New Delhi - 110020'
);

-- ─────────────────────────────────────────────
-- MEDICINES
-- ─────────────────────────────────────────────
INSERT INTO medicines
    (name, manufacturer, price, quantity, reorder_level,
     expiry_date, category_id, supplier_id)
VALUES
-- Tablets
('Paracetamol 500mg',       'Sun Pharma',     5.50,  500, 50, '2026-12-31', 1, 1),
('Aspirin 75mg',            'Bayer',           8.00,  300, 30, '2026-10-31', 1, 1),
('Metformin 500mg',         'Cipla',          12.00,  200, 20, '2027-03-31', 1, 2),
('Atorvastatin 10mg',       'Dr. Reddys',     25.00,  150, 15, '2027-06-30', 1, 3),
('Amlodipine 5mg',          'Sun Pharma',     18.00,  180, 20, '2026-08-31', 1, 1),
('Omeprazole 20mg',         'Aurobindo',      22.00,  250, 25, '2027-01-31', 1, 4),
('Cetirizine 10mg',         'Mankind',        10.00,  400, 40, '2027-05-31', 1, 5),
('Amoxicillin 500mg',       'Cipla',          35.00,  120, 15, '2026-09-30', 1, 2),

-- Capsules
('Omeprazole 40mg Cap',     'Sun Pharma',     28.00,  200, 20, '2027-02-28', 2, 1),
('Amoxicillin 250mg Cap',   'Dr. Reddys',     30.00,  180, 18, '2026-11-30', 2, 3),
('Vitamin E 400IU Cap',     'Mankind',        45.00,  100, 10, '2027-08-31', 2, 5),
('Fish Oil 1000mg Cap',     'Aurobindo',      60.00,   80, 10, '2027-07-31', 2, 4),

-- Syrups
('Paracetamol Syrup 60ml',  'Cipla',          35.00,  150, 20, '2026-06-30', 3, 2),
('Cough Syrup 100ml',       'Sun Pharma',     55.00,  100, 15, '2026-07-31', 3, 1),
('Antacid Syrup 200ml',     'Mankind',        65.00,   90, 10, '2027-03-31', 3, 5),
('Iron Syrup 150ml',        'Dr. Reddys',     80.00,   70, 10, '2026-12-31', 3, 3),

-- Injections
('Insulin Injection 10ml',  'Biocon',        250.00,   50,  5, '2026-05-31', 4, 2),
('Vitamin B12 Injection',   'Sun Pharma',    120.00,   80, 10, '2027-01-31', 4, 1),
('Dexamethasone Inj 2ml',   'Aurobindo',      85.00,   60,  8, '2026-10-31', 4, 4),

-- Topical Creams
('Betadine Ointment 20g',   'Win Medicare',   45.00,  120, 15, '2027-04-30', 5, 2),
('Clotrimazole Cream 15g',  'Cipla',          38.00,  100, 12, '2027-06-30', 5, 2),
('Diclofenac Gel 30g',      'Mankind',        55.00,  110, 15, '2026-11-30', 5, 5),

-- Eye Drops
('Ciprofloxacin Eye Drop',  'Sun Pharma',     65.00,   80, 10, '2026-09-30', 6, 1),
('Lubricant Eye Drop 10ml', 'Allergan',       95.00,   60,  8, '2027-05-31', 6, 3),

-- Vitamins
('Vitamin C 500mg',         'Mankind',        20.00,  300, 30, '2027-09-30', 10, 5),
('Vitamin D3 1000IU',       'Sun Pharma',     35.00,  200, 20, '2027-10-31', 10, 1),
('Multivitamin Tablet',     'Dr. Reddys',     55.00,  150, 15, '2027-08-31', 10, 3),
('Zinc 50mg Tablet',        'Aurobindo',      25.00,  180, 18, '2027-07-31', 10, 4);

-- ─────────────────────────────────────────────
-- CUSTOMERS
-- ─────────────────────────────────────────────
INSERT INTO customers (name, contact_number, email, address) VALUES
('Rajesh Kumar',        '9876541230', 'rajesh@gmail.com',     '12, Anna Nagar, Chennai - 600040'),
('Priya Sharma',        '9123450987', 'priya@gmail.com',      '45, T Nagar, Chennai - 600017'),
('Suresh Babu',         '9988001122', 'suresh@gmail.com',     '78, Velachery, Chennai - 600042'),
('Meena Devi',          '9765001234', 'meena@gmail.com',      '23, Adyar, Chennai - 600020'),
('Arun Krishnan',       '9871002345', 'arun@gmail.com',       '56, Tambaram, Chennai - 600045'),
('Lakshmi Narayanan',   '9123003456', 'lakshmi@gmail.com',    '89, Porur, Chennai - 600116'),
('Venkat Raman',        '9876004567', 'venkat@gmail.com',     '34, Mylapore, Chennai - 600004'),
('Deepa Sundaram',      '9988005678', 'deepa@gmail.com',      '67, Guindy, Chennai - 600032'),
('Karthik Murugan',     '9765006789', 'karthik@gmail.com',    '90, Chromepet, Chennai - 600044'),
('Anitha Selvam',       '9871007890', 'anitha@gmail.com',     '12, Sholinganallur, Chennai - 600119');

-- ─────────────────────────────────────────────
-- SALES (Sample transactions)
-- ─────────────────────────────────────────────
INSERT INTO sales (customer_id, sale_date, total_amount, payment_mode) VALUES
(1, '2026-04-01 10:30:00', 150.00, 'CASH'),
(2, '2026-04-02 11:15:00', 280.00, 'CARD'),
(3, '2026-04-03 09:45:00',  95.00, 'UPI'),
(4, '2026-04-04 14:20:00', 420.00, 'CASH'),
(5, '2026-04-05 16:00:00', 175.00, 'CARD'),
(1, '2026-04-06 10:00:00', 310.00, 'UPI'),
(6, '2026-04-07 13:30:00',  88.00, 'CASH'),
(7, '2026-04-08 15:45:00', 560.00, 'CARD'),
(8, '2026-04-09 11:00:00', 230.00, 'UPI'),
(9, '2026-04-10 09:30:00', 145.00, 'CASH');

-- ─────────────────────────────────────────────
-- SALE ITEMS
-- ─────────────────────────────────────────────
INSERT INTO sale_items (sale_id, medicine_id, quantity, unit_price, subtotal) VALUES
-- Sale 1
(1,  1,  10,  5.50,  55.00),
(1,  7,   5, 10.00,  50.00),
(1, 25,   2, 20.00,  40.00),
-- Sale 2
(2,  3,   5, 12.00,  60.00),
(2,  4,   3, 25.00,  75.00),
(2,  6,   5, 22.00, 110.00),
-- Sale 3
(3,  1,   5,  5.50,  27.50),
(3, 13,   2, 35.00,  70.00),
-- Sale 4
(4,  5,  10, 18.00, 180.00),
(4,  8,   4, 35.00, 140.00),
(4, 22,   2, 55.00, 110.00),
-- Sale 5
(5, 14,   2, 55.00, 110.00),
(5,  7,   5, 10.00,  50.00),
(5,  1,   3,  5.50,  16.50),
-- Sale 6
(6,  4,   5, 25.00, 125.00),
(6, 27,   5, 35.00, 175.00),
-- Sale 7
(7, 13,   2, 35.00,  70.00),
(7,  1,   2,  5.50,  11.00),
-- Sale 8
(8, 17,   2,250.00, 500.00),
(8,  1,   4,  5.50,  22.00),
-- Sale 9
(9, 15,   3, 65.00, 195.00),
(9,  1,   2,  5.50,  11.00),
-- Sale 10
(10, 7,   5, 10.00,  50.00),
(10, 1,  10,  5.50,  55.00),
(10,25,   2, 20.00,  40.00);

-- ═══════════════════════════════════════════════
--   USEFUL QUERIES FOR TESTING
-- ═══════════════════════════════════════════════

-- View all medicines with category and supplier
SELECT
    m.id,
    m.name,
    m.manufacturer,
    m.price,
    m.quantity,
    m.reorder_level,
    m.expiry_date,
    c.name  AS category,
    s.name  AS supplier
FROM medicines m
LEFT JOIN categories c ON m.category_id = c.id
LEFT JOIN suppliers  s ON m.supplier_id  = s.id
ORDER BY m.name;

-- Low stock medicines
SELECT name, quantity, reorder_level
FROM medicines
WHERE quantity <= reorder_level
ORDER BY quantity ASC;

-- Expiring medicines (within 3 months)
SELECT name, quantity, expiry_date
FROM medicines
WHERE expiry_date <= DATE_ADD(CURDATE(), INTERVAL 3 MONTH)
ORDER BY expiry_date ASC;

-- Total revenue
SELECT
    COUNT(id)           AS total_sales,
    SUM(total_amount)   AS total_revenue,
    AVG(total_amount)   AS avg_sale_value
FROM sales;

-- Sales by payment mode
SELECT
    payment_mode,
    COUNT(id)           AS total_transactions,
    SUM(total_amount)   AS total_amount
FROM sales
GROUP BY payment_mode;

-- Top selling medicines
SELECT
    m.name,
    SUM(si.quantity)    AS total_sold,
    SUM(si.subtotal)    AS total_revenue
FROM sale_items si
JOIN medicines m ON si.medicine_id = m.id
GROUP BY m.id, m.name
ORDER BY total_sold DESC
LIMIT 10;

-- Sales by date
SELECT
    DATE(sale_date)     AS sale_date,
    COUNT(id)           AS total_sales,
    SUM(total_amount)   AS daily_revenue
FROM sales
GROUP BY DATE(sale_date)
ORDER BY sale_date DESC;

-- Customer purchase history
SELECT
    c.name              AS customer,
    COUNT(s.id)         AS total_purchases,
    SUM(s.total_amount) AS total_spent
FROM sales s
JOIN customers c ON s.customer_id = c.id
GROUP BY c.id, c.name
ORDER BY total_spent DESC;
