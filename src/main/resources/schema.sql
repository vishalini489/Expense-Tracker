-- ============================================================
-- Expense Tracker Database Schema & Sample Data
-- ============================================================

CREATE DATABASE IF NOT EXISTS expense_tracker;
USE expense_tracker;

CREATE TABLE IF NOT EXISTS expenses (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    title          VARCHAR(100)   NOT NULL,
    amount         DECIMAL(12, 2) NOT NULL,
    category       VARCHAR(50)    NOT NULL,
    expense_date   DATE           NOT NULL,
    payment_method VARCHAR(50)    NOT NULL,
    notes          VARCHAR(500),
    created_at     DATETIME       NOT NULL,
    updated_at     DATETIME,
    CONSTRAINT chk_amount CHECK (amount > 0)
);

-- Sample Data
INSERT INTO expenses (title, amount, category, expense_date, payment_method, notes, created_at, updated_at) VALUES
  ('Grocery Shopping',     4850.00, 'Food',           '2025-05-28', 'Credit Card', 'Monthly groceries from BigBasket',    NOW(), NOW()),
  ('Netflix Subscription', 649.00,  'Entertainment',  '2025-05-25', 'Credit Card', 'Monthly streaming subscription',      NOW(), NOW()),
  ('Petrol Fill',          2200.00, 'Transportation', '2025-05-24', 'UPI',         'Full tank at HP Petrol Pump',         NOW(), NOW()),
  ('Electricity Bill',     3100.00, 'Utilities',      '2025-05-20', 'Net Banking', 'TNEB monthly bill',                   NOW(), NOW()),
  ('Restaurant Dinner',    1850.00, 'Food',           '2025-05-18', 'Debit Card',  'Family dinner at Anjappar',           NOW(), NOW()),
  ('Amazon Purchase',      2299.00, 'Shopping',       '2025-05-15', 'Credit Card', 'Books and stationery',                NOW(), NOW()),
  ('Gym Membership',       1500.00, 'Health',         '2025-05-01', 'Net Banking', 'Monthly gym membership',              NOW(), NOW()),
  ('Mobile Recharge',      599.00,  'Utilities',      '2025-05-10', 'UPI',         'Airtel 84-day recharge',              NOW(), NOW()),
  ('Movie Tickets',        780.00,  'Entertainment',  '2025-04-22', 'Credit Card', 'Weekend movie at PVR',                NOW(), NOW()),
  ('Medical Checkup',      2500.00, 'Health',         '2025-04-25', 'Cash',        'Annual health checkup at Apollo',     NOW(), NOW()),
  ('Office Lunch',         450.00,  'Food',           '2025-04-20', 'Cash',        'Team lunch',                          NOW(), NOW()),
  ('Auto Rickshaw',        350.00,  'Transportation', '2025-04-18', 'UPI',         'Daily commute',                       NOW(), NOW()),
  ('Online Course',        3999.00, 'Education',      '2025-04-15', 'Credit Card', 'Udemy Spring Boot course',            NOW(), NOW()),
  ('Water Bill',           300.00,  'Utilities',      '2025-04-10', 'Net Banking', 'Monthly water charges',               NOW(), NOW()),
  ('Clothes Shopping',     4200.00, 'Shopping',       '2025-03-28', 'Debit Card',  'New clothes from Myntra',             NOW(), NOW());
