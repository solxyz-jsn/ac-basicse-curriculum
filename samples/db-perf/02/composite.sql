\pset footer off
-- 画面: ある得意先の、新しい受注 10 件
-- 1. 受注日時だけの索引
CREATE INDEX by_date ON orders (ordered_at);
ANALYZE orders;
EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT order_no, ordered_at FROM orders WHERE customer_id = 100 ORDER BY ordered_at DESC LIMIT 10;
DROP INDEX by_date;

-- 2. 得意先だけの索引
CREATE INDEX by_customer ON orders (customer_id);
ANALYZE orders;
EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT order_no, ordered_at FROM orders WHERE customer_id = 100 ORDER BY ordered_at DESC LIMIT 10;
DROP INDEX by_customer;

-- 3. 得意先、受注日時の順の索引
CREATE INDEX by_customer_date ON orders (customer_id, ordered_at);
ANALYZE orders;
EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT order_no, ordered_at FROM orders WHERE customer_id = 100 ORDER BY ordered_at DESC LIMIT 10;
