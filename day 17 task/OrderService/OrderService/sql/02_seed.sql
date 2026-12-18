USE order_db;
INSERT INTO products (name, price, stock) VALUES
  ('Laptop',     55000.00, 10),
  ('Keyboard',    1500.00, 50),
  ('Headphones',  3200.00,  5);

INSERT INTO orders (customer_name, product_id, quantity, total_amount, status) VALUES
  ('alice', 1, 1, 55000.00, 'PLACED'),
  ('bob',   2, 2,  3000.00, 'PLACED'),
  ('carol', 3, 1,  3200.00, 'SHIPPED');
