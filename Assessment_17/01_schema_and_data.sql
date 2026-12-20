CREATE DATABASE IF NOT EXISTS day17_order_db;
USE day17_order_db;

DROP VIEW IF EXISTS vw_order_summary;
DROP PROCEDURE IF EXISTS sp_place_order;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;

CREATE TABLE products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(100) NOT NULL UNIQUE,
    price DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL CHECK (stock >= 0)
);

CREATE TABLE orders (
    order_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PLACED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_product FOREIGN KEY (product_id) REFERENCES products(product_id)
);

INSERT INTO products(product_name, price, stock) VALUES
('Keyboard', 1200.00, 25),
('Mouse', 650.00, 40),
('Monitor', 12500.00, 3);

CREATE OR REPLACE VIEW vw_order_summary AS
SELECT o.order_id, p.product_name, o.quantity, o.unit_price, o.total_amount,
       o.status, o.created_at
FROM orders o JOIN products p ON p.product_id = o.product_id;

DELIMITER //
CREATE PROCEDURE sp_place_order(
    IN p_product_id INT,
    IN p_quantity INT,
    OUT p_order_id BIGINT,
    OUT p_status VARCHAR(40)
)
proc: BEGIN
    DECLARE v_stock INT DEFAULT 0;
    DECLARE v_price DECIMAL(10,2) DEFAULT 0.00;

    SET p_order_id = NULL;
    SET p_status = 'FAILED';

    IF p_quantity <= 0 THEN
        SET p_status = 'INVALID_QUANTITY';
        LEAVE proc;
    END IF;

    SELECT stock, price INTO v_stock, v_price
    FROM products
    WHERE product_id = p_product_id
    FOR UPDATE;

    IF v_stock IS NULL THEN
        SET p_status = 'PRODUCT_NOT_FOUND';
        LEAVE proc;
    END IF;

    IF v_stock < p_quantity THEN
        SET p_status = 'INSUFFICIENT_STOCK';
        LEAVE proc;
    END IF;

    UPDATE products SET stock = stock - p_quantity
    WHERE product_id = p_product_id;

    INSERT INTO orders(product_id, quantity, unit_price, total_amount, status)
    VALUES(p_product_id, p_quantity, v_price, v_price * p_quantity, 'PLACED');

    SET p_order_id = LAST_INSERT_ID();
    SET p_status = 'SUCCESS';
END//
DELIMITER ;
