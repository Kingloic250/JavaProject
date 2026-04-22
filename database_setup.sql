-- Smart Personal Budget Tracker - Database Setup
-- Run this script in MySQL to create the database

CREATE DATABASE IF NOT EXISTS budget_tracker;
USE budget_tracker;

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'USER') NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Categories Table
CREATE TABLE IF NOT EXISTS categories (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    created_by INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL
);

-- 3. Transactions Table
CREATE TABLE IF NOT EXISTS transactions (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    category_id INT,
    type ENUM('INCOME', 'EXPENSE') NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    description VARCHAR(255),
    transaction_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

-- 4. Budgets Table
CREATE TABLE IF NOT EXISTS budgets (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    category_id INT,
    amount DECIMAL(10,2) NOT NULL,
    month VARCHAR(7) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
    UNIQUE KEY unique_user_category_month (user_id, category_id, month)
);

-- Insert default admin user (password: admin123)
INSERT INTO users (username, password, role) VALUES 
('admin', 'admin123', 'ADMIN');

-- Insert default categories
INSERT INTO categories (name, description, created_by) VALUES 
('General', 'General category', 1),
('Salary', 'Monthly salary income', 1),
('Freelance', 'Freelance work income', 1),
('Food', 'Food and groceries', 1),
('Transport', 'Transportation expenses', 1),
('Entertainment', 'Movies, games, hobbies', 1),
('Utilities', 'Electricity, water, internet', 1),
('Healthcare', 'Medical expenses', 1),
('Shopping', 'Clothing and shopping', 1);

-- Insert sample regular user (password: user123)
INSERT INTO users (username, password, role) VALUES 
('user', 'user123', 'USER');

-- Update existing transactions and budgets with null category_id to General (id=1)
UPDATE transactions SET category_id = 1 WHERE category_id IS NULL;
UPDATE budgets SET category_id = 1 WHERE category_id IS NULL;
