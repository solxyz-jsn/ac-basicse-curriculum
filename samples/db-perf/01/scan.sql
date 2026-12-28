\pset footer off
-- 1. 索引がないとき
EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT order_no, amount FROM orders WHERE customer_id = 100;

CREATE INDEX orders_customer ON orders (customer_id);
ANALYZE orders;

-- 2. 索引を作ったあと。SQL は同じ
EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT order_no, amount FROM orders WHERE customer_id = 100;
