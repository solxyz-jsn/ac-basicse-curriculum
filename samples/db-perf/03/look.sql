\pset footer off
-- DB が覚えている、status の値の割合
SELECT most_common_vals AS "よくある値", most_common_freqs AS "割合"
FROM pg_stats WHERE tablename = 'orders' AND attname = 'status';

SELECT attname AS "列", n_distinct AS "値の種類" FROM pg_stats
WHERE tablename = 'orders' AND attname IN ('id', 'customer_id', 'status') ORDER BY attname;

UPDATE orders SET status = '取消' WHERE id % 4 = 0;
-- 統計を取ってから変わった行数
SELECT pg_stat_force_next_flush() IS NULL AS "すぐ反映する" \g /dev/null

SELECT n_live_tup AS "行数", n_mod_since_analyze AS "統計の後に変わった行"
FROM pg_stat_user_tables WHERE relname = 'orders';
