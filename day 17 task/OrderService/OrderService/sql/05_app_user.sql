-- Least-privilege application account (do not run the app as root).
DROP USER IF EXISTS 'orderapp'@'localhost';
CREATE USER 'orderapp'@'localhost' IDENTIFIED WITH mysql_native_password BY 'orderapp123';
GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE ON order_db.* TO 'orderapp'@'localhost';
FLUSH PRIVILEGES;
