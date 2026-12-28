\pset footer off
-- 性能の苦情が 3 件来た。どれを、どう直すか
-- A. 未出荷一覧(出荷担当 20 人が、1 日に何十回も開く)
EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT o.order_no, c.name, o.ordered_at
FROM orders o JOIN customers c ON c.id = o.customer_id
WHERE o.status = '未出荷' AND to_char(o.ordered_at, 'YYYY-MM') = '2025-04'
ORDER BY o.ordered_at;

-- B. 担当得意先の一覧(営業 100 人が、毎朝開く)。得意先ごとの最後の受注日を出す
EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT c.id, c.name, (SELECT max(o.ordered_at) FROM orders o WHERE o.customer_id = c.id) AS last_ordered_at
FROM customers c WHERE c.id <= 200;

-- C. 商品別の出荷数量(月に 1 回、夜間に動く)
EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT l.product, sum(l.quantity)
FROM orders o JOIN order_lines l ON l.order_id = o.id
WHERE o.status = '出荷済'
GROUP BY l.product;
