\pset footer off
CREATE INDEX orders_status ON orders (status);
ANALYZE orders;

-- 夜間バッチで、他システムから 50,000 件を取り込んだ。統計はまだ古い
INSERT INTO orders
SELECT 200000 + i, 'B' || lpad(i::text, 7, '0'), i % 5000 + 1, '取込済', timestamp '2026-01-20' + i * interval '1 second', 5000
FROM generate_series(1, 50000) i;

-- 1. 統計が古いまま
EXPLAIN (ANALYZE, TIMING OFF, SUMMARY OFF)
SELECT o.order_no, c.name FROM orders o JOIN customers c ON c.id = o.customer_id
WHERE o.status = '取込済';

-- 2. 統計を取り直す
ANALYZE orders;
EXPLAIN (ANALYZE, TIMING OFF, SUMMARY OFF)
SELECT o.order_no, c.name FROM orders o JOIN customers c ON c.id = o.customer_id
WHERE o.status = '取込済';
