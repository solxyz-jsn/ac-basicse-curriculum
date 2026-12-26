-- すべての区分を 1 つの表にまとめた「コードマスタ」
CREATE TABLE code_master (
    code_type TEXT,
    code      TEXT,
    name      TEXT NOT NULL,
    PRIMARY KEY (code_type, code)
);
INSERT INTO code_master VALUES
    ('ORDER_STATUS', '1', '受付'), ('ORDER_STATUS', '2', '出荷済'),
    ('PAY_METHOD',   '1', '振込'), ('PAY_METHOD',   '2', '口座振替'), ('PAY_METHOD', '3', '手形');

CREATE TABLE orders (order_no TEXT PRIMARY KEY, status TEXT NOT NULL);

\echo '1. 受注の状態に「3」はないのに、入ってしまう'
INSERT INTO orders VALUES ('A001', '1'), ('A002', '3');

\echo '2. 種類の条件を書き忘れると、行が増え、別の区分の名前が付く'
SELECT o.order_no, m.name FROM orders o JOIN code_master m ON m.code = o.status ORDER BY 1, m.code_type;

\echo '3. 種類を書くと、今度は A002 が消える'
SELECT o.order_no, m.name FROM orders o
JOIN code_master m ON m.code = o.status AND m.code_type = 'ORDER_STATUS' ORDER BY 1;
