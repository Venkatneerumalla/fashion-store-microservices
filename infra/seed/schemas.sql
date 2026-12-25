CREATE DATABASE IF NOT EXISTS auth_db;
CREATE USER IF NOT EXISTS 'auth_user'@'%' IDENTIFIED BY 'auth_pass';
GRANT ALL ON auth_db.* TO 'auth_user'@'%';
FLUSH PRIVILEGES;
CREATE DATABASE IF NOT EXISTS product_db;
CREATE USER IF NOT EXISTS 'product_user'@'%' IDENTIFIED BY 'product_pass';
GRANT ALL ON product_db.* TO 'product_user'@'%';
FLUSH PRIVILEGES;

CREATE DATABASE IF NOT EXISTS order_db;
CREATE USER IF NOT EXISTS 'order_user'@'%' IDENTIFIED BY 'order_pass';
GRANT ALL ON order_db.* TO 'order_user'@'%';
FLUSH PRIVILEGES;

CREATE DATABASE IF NOT EXISTS inventory_db;
CREATE USER IF NOT EXISTS 'inventory_user'@'%' IDENTIFIED BY 'inventory_pass';
GRANT ALL ON inventory_db.* TO 'inventory_user'@'%';
FLUSH PRIVILEGES;

CREATE DATABASE IF NOT EXISTS payment_db;
CREATE USER IF NOT EXISTS 'payment_user'@'%' IDENTIFIED BY 'payment_pass';
GRANT ALL ON payment_db.* TO 'payment_user'@'%';
FLUSH PRIVILEGES;

CREATE DATABASE IF NOT EXISTS notification_db;
CREATE USER IF NOT EXISTS 'notification_user'@'%' IDENTIFIED BY 'notification_pass';
GRANT ALL ON notification_db.* TO 'notification_user'@'%';
FLUSH PRIVILEGES;
