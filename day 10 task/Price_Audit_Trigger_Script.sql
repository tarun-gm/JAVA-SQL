DROP DATABASE IF EXISTS retail_audit;
CREATE DATABASE retail_audit;
USE retail_audit;

CREATE TABLE product_price (
    product_id    INT PRIMARY KEY,
    product_name  VARCHAR(100) NOT NULL,
    cost_price    DECIMAL(10,2) NOT NULL,
    selling_price DECIMAL(10,2) NOT NULL
);

CREATE TABLE price_audit (
    audit_id   INT PRIMARY KEY AUTO_INCREMENT,
    product_id INT NOT NULL,
    old_price  DECIMAL(10,2),
    new_price  DECIMAL(10,2),
    changed_by VARCHAR(100),
    changed_at DATETIME
);

INSERT INTO product_price VALUES
(1, 'Laptop',   40000, 45000),
(2, 'Mobile',   10000, 12000),
(3, 'Keyboard',   500,   800),
(4, 'Mouse',      200,   350),
(5, 'Monitor',   8000, 10000);

SELECT * FROM product_price;


-- Task 1: AFTER UPDATE trigger (audit)
DELIMITER //

CREATE TRIGGER trg_price_audit_after
AFTER UPDATE ON product_price
FOR EACH ROW
BEGIN
    IF OLD.selling_price <> NEW.selling_price THEN
        INSERT INTO price_audit (product_id, old_price, new_price, changed_by, changed_at)
        VALUES (OLD.product_id, OLD.selling_price, NEW.selling_price, USER(), NOW());
    END IF;
END //

DELIMITER ;


-- Task 2: BEFORE UPDATE trigger (block price below cost)
DELIMITER //

CREATE TRIGGER trg_price_check_before
BEFORE UPDATE ON product_price
FOR EACH ROW
BEGIN
    IF NEW.selling_price < NEW.cost_price THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Selling price cannot be below cost price';
    END IF;
END //

DELIMITER ;


-- Task 3: testing

-- single-row update, one audit row expected
UPDATE product_price SET selling_price = 49000 WHERE product_id = 1;

SELECT * FROM product_price WHERE product_id = 1;
SELECT * FROM price_audit;

-- single-row update below cost, error expected
UPDATE product_price SET selling_price = 35000 WHERE product_id = 1;

SELECT * FROM product_price WHERE product_id = 1;

-- multi-row update, three audit rows expected (trigger fires once per row)
UPDATE product_price SET selling_price = selling_price + 100
WHERE product_id IN (2, 3, 4);

SELECT * FROM product_price WHERE product_id IN (2, 3, 4);
SELECT * FROM price_audit;

-- multi-row update where Keyboard (cost 500) goes below cost
-- whole statement should fail, Mouse must not change either
UPDATE product_price SET selling_price = 300 WHERE product_id IN (3, 4);

SELECT * FROM product_price;
SELECT COUNT(*) AS audit_rows FROM price_audit;

-- update that does not touch the price, no audit row expected
UPDATE product_price SET product_name = 'Laptop Pro' WHERE product_id = 1;

SELECT COUNT(*) AS audit_rows FROM price_audit;


-- Task 5: triggers in the schema
SELECT TRIGGER_NAME, EVENT_MANIPULATION, EVENT_OBJECT_TABLE, ACTION_TIMING
FROM information_schema.TRIGGERS
WHERE TRIGGER_SCHEMA = 'retail_audit';
