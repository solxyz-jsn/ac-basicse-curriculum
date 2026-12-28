\pset footer off
CREATE INDEX orders_customer ON orders (customer_id);
ANALYZE orders;

-- 1. 得意先 1 社の受注と明細
EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT o.order_no, l.product, l.quantity
FROM orders o JOIN order_lines l ON l.order_id = o.id
WHERE o.customer_id = 100;

-- 2. 全部の受注と明細を、商品ごとに集計
EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT l.product, sum(l.quantity)
FROM orders o JOIN order_lines l ON l.order_id = o.id
WHERE o.status = '出荷済'
GROUP BY l.product;
