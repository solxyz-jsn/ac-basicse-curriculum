-- 移行元: 古いシステムから出した、文字のままのデータ
CREATE TABLE old_customer (code text, name text, tel text, rank text, joined text);
INSERT INTO old_customer VALUES
  ('C001', 'あおい商店',   '03-0000-0001', '1', '20180401'),
  ('C002', 'さくら 物産',  '0300000002',   '2', '20190115'),
  ('C003', 'みなと食品',   '03-0000-0003', '9', '20200230'),
  ('c004', 'ひかり工業',   '',             '1', '20210610'),
  ('C004', '(株)ひかり工業', '03-0000-0004', '1', '20210610'),
  ('C005', 'テスト',       '000',          '1', '99999999');
CREATE TABLE old_order (no text, code text, amount text);
INSERT INTO old_order VALUES
  ('1001', 'C001', '12000'), ('1002', 'C002', '8500'), ('1003', 'C001', '-3000'),
  ('1004', 'C009', '4000'), ('1005', 'c004', '20000'), ('1006', 'C003', '');

-- 移行先: 制約のある表
CREATE TABLE customer (
  code char(4) PRIMARY KEY CHECK (code ~ '^C[0-9]{3}$'),
  name text NOT NULL,
  tel  text,
  rank text NOT NULL CHECK (rank IN ('GOLD', 'NORMAL')),
  joined date
);
CREATE TABLE orders (
  no int PRIMARY KEY,
  code char(4) NOT NULL REFERENCES customer,
  amount int NOT NULL
);
