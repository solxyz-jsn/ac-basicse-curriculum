\pset footer off
-- A: 未出荷は 0.5% だけなので、そこだけの索引にする。日付の条件は、範囲で書く
CREATE INDEX orders_waiting ON orders (ordered_at) WHERE status = '未出荷';
-- B: 得意先ごとに、いちばん新しい日時をすぐに取れる順で並べる
CREATE INDEX orders_customer_date ON orders (customer_id, ordered_at);
VACUUM ANALYZE orders;

EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT o.order_no, c.name, o.ordered_at
FROM orders o JOIN customers c ON c.id = o.customer_id
WHERE o.status = '未出荷' AND o.ordered_at >= '2025-04-01' AND o.ordered_at < '2025-05-01'
ORDER BY o.ordered_at;

EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT c.id, c.name, (SELECT max(o.ordered_at) FROM orders o WHERE o.customer_id = c.id) AS last_ordered_at
FROM customers c WHERE c.id <= 200;

-- 書き換えた A が、元の SQL と同じ行を返すか(どちらかにしかない行の数)
WITH old_sql AS (
  SELECT id FROM orders WHERE status = '未出荷' AND to_char(ordered_at, 'YYYY-MM') = '2025-04'
), new_sql AS (
  SELECT id FROM orders WHERE status = '未出荷' AND ordered_at >= '2025-04-01' AND ordered_at < '2025-05-01'
)
SELECT (SELECT count(*) FROM new_sql) AS "件数",
       (SELECT count(*) FROM (TABLE old_sql EXCEPT TABLE new_sql)) + (SELECT count(*) FROM (TABLE new_sql EXCEPT TABLE old_sql)) AS "違う行";
