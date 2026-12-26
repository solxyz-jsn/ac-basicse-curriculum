-- 答えの例。schema.sql と check.sql を、1 つにまとめたもの
CREATE TABLE department (department_code TEXT PRIMARY KEY, name TEXT NOT NULL);
CREATE TABLE employee (
    employee_no     TEXT PRIMARY KEY,
    name            TEXT NOT NULL,
    department_code TEXT NOT NULL REFERENCES department  -- 今の部署
);
CREATE TABLE category (category_code TEXT PRIMARY KEY, name TEXT NOT NULL, sort_order INTEGER NOT NULL);
CREATE TABLE equipment (
    equipment_no  TEXT PRIMARY KEY,
    name          TEXT NOT NULL,
    category_code TEXT NOT NULL REFERENCES category,
    discarded_on  DATE                                   -- 廃棄した日。使っているうちは NULL
);
CREATE TABLE lending (
    lending_id      INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    equipment_no    TEXT NOT NULL REFERENCES equipment,
    employee_no     TEXT NOT NULL REFERENCES employee,
    department_code TEXT NOT NULL REFERENCES department, -- 貸した日の部署。今の部署とは、別の事実
    lent_on         DATE NOT NULL,
    due_on          DATE NOT NULL,
    returned_on     DATE,                                -- 返していないうちは NULL
    CHECK (due_on >= lent_on),
    CHECK (returned_on >= lent_on)
);
-- 返していない貸出は、1 つの備品に 1 件だけ
CREATE UNIQUE INDEX lending_not_returned ON lending (equipment_no) WHERE returned_on IS NULL;

INSERT INTO department VALUES ('D1', '営業部'), ('D2', '開発部');
INSERT INTO employee VALUES ('E01', '佐藤', 'D1'), ('E02', '鈴木', 'D2');
INSERT INTO category VALUES ('PC', 'PC', 1), ('DISPLAY', '表示', 2);
INSERT INTO equipment VALUES ('B001', 'ノート PC 1号', 'PC'), ('B010', 'プロジェクター', 'DISPLAY');
INSERT INTO lending (equipment_no, employee_no, department_code, lent_on, due_on, returned_on) VALUES
    ('B001', 'E01', 'D1', '2026-12-01', '2026-12-05', '2026-12-04'),
    ('B010', 'E01', 'D1', '2026-12-01', '2026-12-05', NULL),
    ('B001', 'E02', 'D2', '2026-12-07', '2026-12-10', NULL);

\echo '貸し出し中のもの'
SELECT l.lending_id, q.name AS 備品, e.name AS 社員, l.due_on
FROM lending l JOIN equipment q USING (equipment_no) JOIN employee e USING (employee_no) JOIN category c USING (category_code)
WHERE l.returned_on IS NULL ORDER BY c.sort_order;

\echo '貸し出し中の備品を、もう一度貸す'
INSERT INTO lending (equipment_no, employee_no, department_code, lent_on, due_on)
VALUES ('B001', 'E01', 'D1', '2026-12-08', '2026-12-09');

\echo '佐藤さんが異動した後の、貸出 1 の部署'
UPDATE employee SET department_code = 'D2' WHERE employee_no = 'E01';
SELECT l.lending_id, d.name AS 貸した日の部署, n.name AS 今の部署
FROM lending l JOIN department d USING (department_code)
JOIN employee e USING (employee_no) JOIN department n ON n.department_code = e.department_code
WHERE l.lending_id = 1;

\echo '返却予定日が、貸出日より前'
INSERT INTO lending (equipment_no, employee_no, department_code, lent_on, due_on)
VALUES ('B010', 'E01', 'D1', '2026-12-08', '2026-12-07');
