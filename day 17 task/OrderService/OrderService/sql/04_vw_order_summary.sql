USE order_db;
CREATE OR REPLACE VIEW vw_order_summary AS
SELECT o.order_id,
       o.customer_name,
       p.name          AS product_name,
       o.quantity,
       o.total_amount,
       o.status,
       o.created_at
FROM   orders o
JOIN   products p ON p.product_id = o.product_id;
