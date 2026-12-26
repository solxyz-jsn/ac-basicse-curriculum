-- PostgreSQL は、表を変える命令も取り消せる
CREATE TABLE orders (order_no TEXT);
INSERT INTO orders VALUES ('A001');
BEGIN;
UPDATE orders SET order_no = 'まちがい';
ALTER TABLE orders ADD COLUMN memo TEXT;
ROLLBACK;
SELECT * FROM orders;
