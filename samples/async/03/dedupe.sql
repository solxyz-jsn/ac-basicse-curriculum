CREATE TABLE stock (item text PRIMARY KEY, quantity int NOT NULL, version int NOT NULL);
CREATE TABLE done (message_id text PRIMARY KEY, at timestamptz NOT NULL DEFAULT now());
INSERT INTO stock VALUES ('P001', 100, 0);

-- 1 回目。番号を記録するのと、在庫を減らすのは、同じトランザクション
BEGIN;
INSERT INTO done (message_id) VALUES ('m1') ON CONFLICT DO NOTHING RETURNING message_id;
UPDATE stock SET quantity = quantity - 10 WHERE item = 'P001';
COMMIT;
-- 2 回目が届いた。番号が入らない(0 行)ので、在庫には触らずに「済んだ」と返す
BEGIN;
INSERT INTO done (message_id) VALUES ('m1') ON CONFLICT DO NOTHING RETURNING message_id;
COMMIT;
SELECT quantity FROM stock;

-- 順番が入れ替わった知らせ。新しい版(3)の後に、古い版(2)が届く
UPDATE stock SET quantity = 70, version = 3 WHERE item = 'P001' AND version < 3 RETURNING quantity, version;
UPDATE stock SET quantity = 85, version = 2 WHERE item = 'P001' AND version < 2 RETURNING quantity, version;
SELECT quantity, version FROM stock;
