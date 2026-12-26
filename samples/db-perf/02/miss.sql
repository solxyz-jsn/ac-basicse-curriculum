\pset footer off
CREATE INDEX orders_ordered_at ON orders (ordered_at);
CREATE INDEX orders_order_no ON orders (order_no text_pattern_ops);
ANALYZE orders;

-- 1. 列を加工すると、索引を使えない
EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT id FROM orders WHERE to_char(ordered_at, 'YYYY-MM-DD') = '2025-04-01';

-- 2. 列はそのままにして、条件の側を範囲にする
EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT id FROM orders WHERE ordered_at >= '2025-04-01' AND ordered_at < '2025-04-02';

-- 3. 前方一致は使える
EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT id FROM orders WHERE order_no LIKE 'A00123%';

-- 4. 中間一致は使えない
EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT id FROM orders WHERE order_no LIKE '%123%';
