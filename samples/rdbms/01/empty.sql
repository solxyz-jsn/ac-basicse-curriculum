-- 会員の電話番号。3 人目は「空の文字」、4 人目は「分からない(NULL)」
CREATE TABLE member (id INTEGER, name TEXT, tel TEXT);
INSERT INTO member VALUES (1, '佐藤', '03-1111-1111'), (2, '鈴木', '03-2222-2222'), (3, '高橋', ''), (4, '田中', NULL);

-- PostgreSQL は、空の文字と NULL を分ける
SELECT count(*) FILTER (WHERE tel IS NULL) AS tel_is_null,
       count(*) FILTER (WHERE tel = '')    AS tel_is_empty
FROM member;

-- Oracle と同じ中身にする。Oracle では、入れたときに '' が NULL になっている
CREATE TABLE member_oracle AS SELECT id, name, NULLIF(tel, '') AS tel FROM member;
SELECT count(*) FILTER (WHERE tel IS NULL) AS tel_is_null,
       count(*) FILTER (WHERE tel = '')    AS tel_is_empty
FROM member_oracle;

-- 文字をつなぐ。PostgreSQL は、NULL が 1 つでもあると、全部が NULL になる
SELECT name, name || ' ' || tel AS label FROM member_oracle WHERE id IN (1, 4) ORDER BY id;
SELECT name, concat(name, ' ', tel) AS label FROM member_oracle WHERE id IN (1, 4) ORDER BY id;
