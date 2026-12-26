-- Oracle の SQL。このカリキュラムの環境では動かせない

-- 1 電話番号のない会員
SELECT name FROM member WHERE tel IS NULL ORDER BY id;

-- 2 会員の表示名。電話番号のない人も出す
SELECT name || ' ' || tel FROM member ORDER BY id;

-- 3 12 月 8 日の注文
SELECT order_no FROM orders WHERE TRUNC(ordered_at) = DATE '2026-12-08' ORDER BY order_no;

-- 4 金額の大きい順に 2 件
SELECT * FROM (SELECT order_no, amount FROM orders ORDER BY amount DESC) WHERE ROWNUM <= 2;

-- 5 注文のない会員も出す
SELECT m.name, o.order_no FROM member m, orders o WHERE m.id = o.member_id (+) ORDER BY m.id, o.order_no;

-- 6 区分を言葉にする
SELECT order_no, DECODE(status, '1', '受付', '2', '出荷', '不明') FROM orders ORDER BY order_no;

-- 7 次の番号と、今の日時
SELECT order_seq.NEXTVAL, SYSDATE FROM DUAL;
