-- だれが、いつ、何を変えたか。書き忘れないように、DB に書かせる
CREATE TABLE customer (customer_code TEXT PRIMARY KEY, name TEXT NOT NULL, credit_limit INTEGER NOT NULL);
CREATE TABLE customer_history (
    history_id    INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    changed_by    TEXT NOT NULL,
    customer_code TEXT NOT NULL,
    old_row       JSONB,
    new_row       JSONB
);
CREATE FUNCTION write_history() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO customer_history (changed_by, customer_code, old_row, new_row)
    VALUES (current_setting('app.login_user'), NEW.customer_code, to_jsonb(OLD), to_jsonb(NEW));
    RETURN NEW;
END $$;
CREATE TRIGGER customer_audit AFTER UPDATE ON customer FOR EACH ROW EXECUTE FUNCTION write_history();

INSERT INTO customer VALUES ('C01', '青葉商事', 1000000);
SET app.login_user = 'sato';
UPDATE customer SET credit_limit = 3000000 WHERE customer_code = 'C01';
SET app.login_user = 'suzuki';
UPDATE customer SET credit_limit = 500000 WHERE customer_code = 'C01';

SELECT changed_by, old_row->>'credit_limit' AS 前, new_row->>'credit_limit' AS 後
FROM customer_history ORDER BY history_id;
