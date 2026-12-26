-- 一意の決まりと NULL。PostgreSQL は、NULL を何件でも入れられる
CREATE TABLE member (id INTEGER, mail TEXT UNIQUE);
INSERT INTO member VALUES (1, NULL), (2, NULL);
SELECT count(*) FROM member;

-- SQL Server と同じ動き。NULL は 1 件だけ
CREATE TABLE member_ss (id INTEGER, mail TEXT UNIQUE NULLS NOT DISTINCT);
INSERT INTO member_ss VALUES (1, NULL);
INSERT INTO member_ss VALUES (2, NULL);
