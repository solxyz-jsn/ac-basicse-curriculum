\pset footer off
CREATE INDEX all_status ON orders (status);
CREATE INDEX only_waiting ON orders (ordered_at) WHERE status = '未出荷';
ANALYZE orders;

-- 0.5% しかない「未出荷」
EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT order_no FROM orders WHERE status = '未出荷' ORDER BY ordered_at;

-- 99.5% ある「出荷済」。索引があっても使わない
EXPLAIN (ANALYZE, COSTS OFF, TIMING OFF, SUMMARY OFF)
SELECT order_no FROM orders WHERE status = '出荷済';

-- 索引の大きさ(8 KB のブロックの数)
SELECT relname AS "索引", relpages AS "ブロック数" FROM pg_class
WHERE relname IN ('all_status', 'only_waiting') ORDER BY relname;
