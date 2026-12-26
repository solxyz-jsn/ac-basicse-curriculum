CREATE TABLE member (
    member_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email     TEXT    NOT NULL UNIQUE,
    deleted   BOOLEAN NOT NULL DEFAULT false
);
INSERT INTO member (email) VALUES ('sato@example.com');
UPDATE member SET deleted = true WHERE email = 'sato@example.com';

\echo '1. 退会した人が、同じメールアドレスで入り直せない'
INSERT INTO member (email) VALUES ('sato@example.com');

\echo '2. 消していない行だけを、一意にする'
ALTER TABLE member DROP CONSTRAINT member_email_key;
CREATE UNIQUE INDEX member_email_active ON member (email) WHERE NOT deleted;
INSERT INTO member (email) VALUES ('sato@example.com');
INSERT INTO member (email) VALUES ('sato@example.com');
SELECT * FROM member ORDER BY member_id;
