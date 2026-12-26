-- 在庫を減らして、受注を登録する。途中で失敗したらどうなるか
CREATE TABLE stock (product_code TEXT PRIMARY KEY, quantity INTEGER NOT NULL CHECK (quantity >= 0));
CREATE TABLE orders (order_no TEXT PRIMARY KEY, product_code TEXT NOT NULL, quantity INTEGER NOT NULL);
INSERT INTO stock VALUES ('P001', 10);
INSERT INTO orders VALUES ('A001', 'P001', 2);

\echo '1. トランザクションなし。受注番号が重なって、2 つ目が失敗する'
UPDATE stock SET quantity = quantity - 3 WHERE product_code = 'P001';
INSERT INTO orders VALUES ('A001', 'P001', 3);
SELECT quantity AS 在庫, (SELECT count(*) FROM orders) AS 受注の件数 FROM stock;

UPDATE stock SET quantity = 10;

\echo '2. トランザクションあり。同じ失敗をする'
BEGIN;
UPDATE stock SET quantity = quantity - 3 WHERE product_code = 'P001';
INSERT INTO orders VALUES ('A001', 'P001', 3);
COMMIT;
SELECT quantity AS 在庫, (SELECT count(*) FROM orders) AS 受注の件数 FROM stock;
