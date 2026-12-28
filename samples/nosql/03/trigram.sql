-- 商品 20 万件。名前の途中の文字で探す
CREATE TABLE item (id int PRIMARY KEY, name text NOT NULL);
INSERT INTO item SELECT i, (ARRAY['椅子','机','本棚','照明','時計'])[1 + i % 5] || ' ' || md5(i::text) FROM generate_series(1, 200000) i;
VACUUM ANALYZE item;
SET max_parallel_workers_per_gather = 0;

EXPLAIN (ANALYZE, BUFFERS, COSTS OFF, TIMING OFF, SUMMARY OFF) SELECT * FROM item WHERE name LIKE '%c4ca42%';

-- PostgreSQL の中の部品だけで、途中の文字を速く探す
CREATE EXTENSION pg_trgm;
CREATE INDEX item_name ON item USING gin (name gin_trgm_ops);
EXPLAIN (ANALYZE, BUFFERS, COSTS OFF, TIMING OFF, SUMMARY OFF) SELECT * FROM item WHERE name LIKE '%c4ca42%';
