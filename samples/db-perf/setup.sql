-- 得意先 5,000 社、受注 200,000 件、受注明細 400,000 件。索引は主キーだけ
CREATE TABLE customers (
  id   integer PRIMARY KEY,
  name text NOT NULL,
  area text NOT NULL
);
CREATE TABLE orders (
  id          integer PRIMARY KEY,
  order_no    text NOT NULL,
  customer_id integer NOT NULL,
  status      text NOT NULL,
  ordered_at  timestamp NOT NULL,
  amount      integer NOT NULL
);
CREATE TABLE order_lines (
  order_id integer NOT NULL,
  line_no  integer NOT NULL,
  product  text NOT NULL,
  quantity integer NOT NULL,
  PRIMARY KEY (order_id, line_no)
);

INSERT INTO customers
SELECT i, '得意先' || i, (ARRAY['東京','大阪','名古屋','福岡','札幌'])[i % 5 + 1]
FROM generate_series(1, 5000) i;

-- 受注は 2023-01-01 から約 8 分おき。200 件に 1 件が未出荷
INSERT INTO orders
SELECT i, 'A' || lpad(i::text, 7, '0'), i * 7919 % 5000 + 1,
       CASE WHEN i % 200 = 0 THEN '未出荷' ELSE '出荷済' END,
       timestamp '2023-01-01' + i * interval '8 minutes', 1000 + i * 31 % 9000
FROM generate_series(1, 200000) i;

INSERT INTO order_lines
SELECT i, n, 'P' || lpad((i * n % 300)::text, 3, '0'), i % 9 + 1
FROM generate_series(1, 200000) i, generate_series(1, 2) n;

VACUUM ANALYZE customers;
VACUUM ANALYZE orders;
VACUUM ANALYZE order_lines;
