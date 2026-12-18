USE order_db;
DROP PROCEDURE IF EXISTS sp_place_order;
DELIMITER $$
-- IN  : customer, product, quantity
-- OUT : new order id, order total
-- The procedure does NOT commit or rollback: the caller (JDBC) owns the
-- transaction. SQLSTATE 45000 = insufficient stock, 45001 = unknown product.
CREATE PROCEDURE sp_place_order(
    IN  p_customer   VARCHAR(100),
    IN  p_product_id INT,
    IN  p_quantity   INT,
    OUT p_order_id   BIGINT,
    OUT p_total      DECIMAL(12,2))
BEGIN
    DECLARE v_price DECIMAL(10,2) DEFAULT NULL;

    -- Row lock serialises concurrent orders for the same product
    SELECT price INTO v_price FROM products
     WHERE product_id = p_product_id FOR UPDATE;

    IF v_price IS NULL THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = 'Product not found';
    END IF;

    SET p_total = v_price * p_quantity;

    -- 1) write the order and audit rows first ...
    INSERT INTO orders (customer_name, product_id, quantity, total_amount, status)
    VALUES (p_customer, p_product_id, p_quantity, p_total, 'PENDING');
    SET p_order_id = LAST_INSERT_ID();

    INSERT INTO order_audit (order_id, action) VALUES (p_order_id, 'ORDER_CREATED');

    -- 2) ... then try to take the stock. If it is not there, fail loudly so
    --    the caller rolls back the two inserts above.
    UPDATE products SET stock = stock - p_quantity
     WHERE product_id = p_product_id AND stock >= p_quantity;

    IF ROW_COUNT() = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Insufficient stock';
    END IF;

    UPDATE orders SET status = 'PLACED' WHERE order_id = p_order_id;
END$$
DELIMITER ;
