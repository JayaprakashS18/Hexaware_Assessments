CREATE DATABASE retail_audit;

USE retail_audit;

-- Product table
CREATE TABLE product_price
(
    product_id INT PRIMARY KEY,
    product_name VARCHAR(100),
    cost_price DECIMAL(10,2),
    selling_price DECIMAL(10,2)
) ENGINE = InnoDB;

-- Audit table
CREATE TABLE price_audit
(
    audit_id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT,
    old_price DECIMAL(10,2),
    new_price DECIMAL(10,2),
    changed_by VARCHAR(100),
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE = InnoDB;

-- Sample records
INSERT INTO product_price VALUES
(1, 'Laptop', 40000, 50000),
(2, 'Mouse', 300, 500),
(3, 'Keyboard', 700, 1000),
(4, 'Monitor', 8000, 10000),
(5, 'Printer', 5000, 6500);

DELIMITER //

-- BEFORE UPDATE trigger
CREATE TRIGGER before_price_update
BEFORE UPDATE ON product_price
FOR EACH ROW
BEGIN
    IF NEW.selling_price < NEW.cost_price THEN

        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT =
        'Selling price cannot be below cost price';

    END IF;
END //

-- AFTER UPDATE trigger
CREATE TRIGGER after_price_update
AFTER UPDATE ON product_price
FOR EACH ROW
BEGIN
    IF OLD.selling_price <> NEW.selling_price THEN

        INSERT INTO price_audit
        (
            product_id,
            old_price,
            new_price,
            changed_by,
            changed_at
        )
        VALUES
        (
            NEW.product_id,
            OLD.selling_price,
            NEW.selling_price,
            USER(),
            CURRENT_TIMESTAMP
        );

    END IF;
END //

DELIMITER ;
