-- 番号は、取り消しても戻らない。Oracle の 受注番号_SEQ.NEXTVAL は、nextval('…') と書く
CREATE SEQUENCE order_seq;
BEGIN;
SELECT nextval('order_seq');
ROLLBACK;
SELECT nextval('order_seq');

-- データだけを移すと、番号は 1 から始まり、前からある行とぶつかる
CREATE TABLE orders (id INTEGER PRIMARY KEY, name TEXT);
INSERT INTO orders VALUES (1, '移行した注文 1'), (2, '移行した注文 2'), (3, '移行した注文 3');
INSERT INTO orders VALUES (nextval('order_seq'), '新しい注文');
SELECT setval('order_seq', (SELECT max(id) FROM orders));
INSERT INTO orders VALUES (nextval('order_seq'), '新しい注文');
SELECT max(id) FROM orders;
