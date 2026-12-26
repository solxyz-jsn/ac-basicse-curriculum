-- 受注の状態を、どう持つか
\echo '1. ただの文字。何でも入る'
CREATE TABLE order_free (order_no TEXT PRIMARY KEY, status TEXT NOT NULL);
INSERT INTO order_free VALUES ('A001', '1'), ('A002', '01'), ('A003', '出荷済'), ('A004', '出荷済み');
SELECT status, count(*) FROM order_free GROUP BY status ORDER BY status;

\echo '2. CHECK。決めた値のほかは入らない'
CREATE TABLE order_check (
    order_no TEXT PRIMARY KEY,
    status   TEXT NOT NULL CHECK (status IN ('RECEIVED', 'SHIPPED', 'CANCELED'))
);
INSERT INTO order_check VALUES ('A001', 'SHIPED');

\echo '3. 区分の表。名前や並び順も、一緒に持てる'
CREATE TABLE order_status (
    status     TEXT PRIMARY KEY,
    name       TEXT    NOT NULL,
    sort_order INTEGER NOT NULL
);
INSERT INTO order_status VALUES ('RECEIVED', '受付', 1), ('SHIPPED', '出荷済', 2), ('CANCELED', '取消', 3);
CREATE TABLE orders (order_no TEXT PRIMARY KEY, status TEXT NOT NULL REFERENCES order_status);
INSERT INTO orders VALUES ('A001', 'SHIPPED'), ('A002', 'RECEIVED');
INSERT INTO orders VALUES ('A003', 'SHIPED');
SELECT o.order_no, s.name FROM orders o JOIN order_status s USING (status) ORDER BY s.sort_order;
