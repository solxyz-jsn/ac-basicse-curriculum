-- 「消す」と呼んでいたものを、業務の言葉で持つ
CREATE TABLE orders (
    order_no    TEXT PRIMARY KEY,
    amount      INTEGER NOT NULL,
    canceled_at TIMESTAMP,
    reason      TEXT,
    CHECK ((canceled_at IS NULL) = (reason IS NULL))  -- 取り消すなら、理由も要る
);
INSERT INTO orders VALUES ('A001', 1000), ('A002', 500);

\echo '1. 受注は「取り消す」。いつ、なぜが残る'
UPDATE orders SET canceled_at = '2026-12-08 10:15' WHERE order_no = 'A002';
UPDATE orders SET canceled_at = '2026-12-08 10:15', reason = '二重登録' WHERE order_no = 'A002';
SELECT * FROM orders ORDER BY 1;

\echo '2. 打ち間違えた明細は、本当に消す。必要なら、別の表に写してから'
CREATE TABLE draft_line (line_no INTEGER PRIMARY KEY, product TEXT NOT NULL);
CREATE TABLE draft_line_deleted (LIKE draft_line, deleted_at TIMESTAMP NOT NULL);
INSERT INTO draft_line VALUES (1, 'ノート'), (2, 'ノーと');
WITH d AS (DELETE FROM draft_line WHERE line_no = 2 RETURNING *)
INSERT INTO draft_line_deleted SELECT d.*, '2026-12-08 10:20' FROM d;
SELECT * FROM draft_line;
SELECT * FROM draft_line_deleted;
