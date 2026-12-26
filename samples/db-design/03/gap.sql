-- DB に番号を作らせる。重ならないが、飛ぶことがある
CREATE TABLE orders (
    order_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    customer TEXT NOT NULL
);
INSERT INTO orders (customer) VALUES ('青葉商事') RETURNING order_id;

BEGIN;
INSERT INTO orders (customer) VALUES ('取り消した受注') RETURNING order_id;
ROLLBACK;

INSERT INTO orders (customer) VALUES ('若松工業') RETURNING order_id;

\echo '2 は、だれにも使われないまま飛んだ'
SELECT * FROM orders ORDER BY order_id;
