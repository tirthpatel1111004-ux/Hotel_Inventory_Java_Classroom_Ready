CREATE DATABASE IF NOT EXISTS hotel_inventory;
USE hotel_inventory;

CREATE TABLE IF NOT EXISTS users (
    employee_id VARCHAR(80) PRIMARY KEY,
    password_hash VARCHAR(200) NOT NULL,
    role VARCHAR(10) NOT NULL
);

CREATE TABLE IF NOT EXISTS categories (
    category_id INT PRIMARY KEY,
    name VARCHAR(60) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS inventory (
    item_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    category_id INT NOT NULL,
    quantity INT NOT NULL,
    minimum_qty INT NOT NULL,
    FOREIGN KEY (category_id) REFERENCES categories(category_id)
);

INSERT IGNORE INTO categories(category_id,name) VALUES
(1,'Guest Supply'),(2,'Bistro'),(3,'Housekeeping'),(4,'Office');

CREATE TABLE IF NOT EXISTS activity (
    activity_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_time DATETIME NOT NULL,
    employee_id VARCHAR(80) NOT NULL,
    action VARCHAR(60) NOT NULL,
    details VARCHAR(500) NOT NULL
);

CREATE TABLE IF NOT EXISTS stock_orders (
    order_id INT PRIMARY KEY AUTO_INCREMENT,
    item_id INT NOT NULL,
    item_name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    supplier VARCHAR(120) NOT NULL,
    status VARCHAR(12) NOT NULL,
    created_by VARCHAR(80) NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (item_id) REFERENCES inventory(item_id),
    INDEX (item_id, status)
);
