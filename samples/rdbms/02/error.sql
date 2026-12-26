-- トランザクションの途中で 1 つ失敗すると、後の SQL は、全部断られる
CREATE TABLE orders (order_no TEXT PRIMARY KEY, amount INTEGER);
INSERT INTO orders VALUES ('A001', 1000);

BEGIN;
INSERT INTO orders VALUES ('A002', 2000);
INSERT INTO orders VALUES ('A001', 9999);
INSERT INTO orders VALUES ('A003', 3000);
COMMIT;
SELECT count(*) FROM orders;

-- 失敗してもよい所は、戻る場所を作っておく。または、ON CONFLICT で失敗にしない
BEGIN;
INSERT INTO orders VALUES ('A002', 2000);
SAVEPOINT before_insert;
INSERT INTO orders VALUES ('A001', 9999);
ROLLBACK TO SAVEPOINT before_insert;
INSERT INTO orders VALUES ('A001', 9999) ON CONFLICT (order_no) DO NOTHING;
INSERT INTO orders VALUES ('A003', 3000);
COMMIT;
SELECT count(*) FROM orders;
