-- 消した印(deleted)を付けて、行を残す
CREATE TABLE customer (
    customer_code TEXT PRIMARY KEY,
    name          TEXT    NOT NULL,
    deleted       BOOLEAN NOT NULL DEFAULT false
);
CREATE TABLE orders (
    order_no      TEXT PRIMARY KEY,
    customer_code TEXT    NOT NULL REFERENCES customer,
    amount        INTEGER NOT NULL,
    deleted       BOOLEAN NOT NULL DEFAULT false
);
INSERT INTO customer VALUES ('C01', '青葉商事'), ('C02', '若松工業');
INSERT INTO orders VALUES ('A001', 'C01', 1000), ('A002', 'C01', 500), ('A003', 'C02', 300);
UPDATE orders SET deleted = true WHERE order_no = 'A002';

\echo '1. 正しい売上'
SELECT sum(amount) FROM orders WHERE NOT deleted;

\echo '2. 条件を書き忘れた帳票。エラーにはならない'
SELECT sum(amount) FROM orders;

\echo '3. 得意先を消した。受注は残っているのに、DB は何も言わない'
UPDATE customer SET deleted = true WHERE customer_code = 'C01';
SELECT o.order_no, c.name, c.deleted FROM orders o JOIN customer c USING (customer_code) WHERE NOT o.deleted ORDER BY 1;

\echo '4. 本当に消そうとすると、DB が止める'
DELETE FROM customer WHERE customer_code = 'C01';
