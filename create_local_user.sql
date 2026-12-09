-- Run as a MySQL administrator AFTER schema.sql. Change the password first.
CREATE USER IF NOT EXISTS 'hotel_app'@'localhost' IDENTIFIED BY 'CHANGE_ME';
GRANT SELECT, INSERT, UPDATE ON hotel_inventory.* TO 'hotel_app'@'localhost';
