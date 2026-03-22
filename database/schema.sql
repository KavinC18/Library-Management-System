-- ============================================================
-- Library Management System — Database Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

-- Tables are auto-created by JPA/Hibernate.
-- This file is for reference and manual setup.

-- Books Table
-- CREATE TABLE IF NOT EXISTS books (
--     id BIGINT AUTO_INCREMENT PRIMARY KEY,
--     title VARCHAR(255) NOT NULL,
--     author VARCHAR(255) NOT NULL,
--     category VARCHAR(100) NOT NULL,
--     isbn VARCHAR(20) UNIQUE,
--     availability BOOLEAN DEFAULT TRUE,
--     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
-- );

-- Users Table
-- CREATE TABLE IF NOT EXISTS users (
--     id BIGINT AUTO_INCREMENT PRIMARY KEY,
--     name VARCHAR(255) NOT NULL,
--     email VARCHAR(255) NOT NULL UNIQUE,
--     phone VARCHAR(20),
--     created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
-- );

-- Borrow Records Table
-- CREATE TABLE IF NOT EXISTS borrow_records (
--     id BIGINT AUTO_INCREMENT PRIMARY KEY,
--     user_id BIGINT NOT NULL,
--     book_id BIGINT NOT NULL,
--     issue_date DATE NOT NULL,
--     due_date DATE NOT NULL,
--     return_date DATE DEFAULT NULL,
--     fine_amount DECIMAL(10, 2) DEFAULT 0.00,
--     FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
--     FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE
-- );

-- ============================================================
-- SQL Query Examples (for demonstration)
-- ============================================================

-- JOIN: Get all borrow records with user and book details
-- SELECT br.id, u.name, b.title, br.issue_date, br.due_date, br.return_date, br.fine_amount
-- FROM borrow_records br
-- JOIN users u ON br.user_id = u.id
-- JOIN books b ON br.book_id = b.id
-- ORDER BY br.issue_date DESC;

-- SUBQUERY: Find books that have been borrowed more than once
-- SELECT b.title, b.author FROM books b
-- WHERE b.id IN (
--     SELECT br.book_id FROM borrow_records br
--     GROUP BY br.book_id HAVING COUNT(*) > 1
-- );

-- AGGREGATION: Count books by category
-- SELECT category, COUNT(*) as count FROM books GROUP BY category ORDER BY count DESC;

-- AGGREGATION: Top borrowers
-- SELECT u.name, COUNT(br.id) as total_borrows, SUM(br.fine_amount) as total_fines
-- FROM users u JOIN borrow_records br ON u.id = br.user_id
-- GROUP BY u.id, u.name ORDER BY total_borrows DESC;
