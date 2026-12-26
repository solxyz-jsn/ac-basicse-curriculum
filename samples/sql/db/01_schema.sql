-- 受注管理の表。コンテナの初回起動時に、ファイル名の順に実行される
CREATE TABLE customer (
    customer_code VARCHAR(10)  PRIMARY KEY,
    name          VARCHAR(50)  NOT NULL,
    prefecture    VARCHAR(10)  NOT NULL,
    email         VARCHAR(100)                 -- 未登録の顧客は NULL
);

CREATE TABLE product (
    product_code VARCHAR(10)   PRIMARY KEY,
    name         VARCHAR(50)   NOT NULL,
    category     VARCHAR(20),                  -- 分類が未設定の商品は NULL
    unit_price   NUMERIC(10,0) NOT NULL
);

CREATE TABLE orders (
    order_no      VARCHAR(10) PRIMARY KEY,
    customer_code VARCHAR(10) REFERENCES customer,  -- 店頭販売(顧客なし)は NULL
    order_date    DATE        NOT NULL,
    status        VARCHAR(10) NOT NULL,             -- 受付 / 出荷済 / 取消
    shipped_date  DATE                              -- 未出荷は NULL
);

CREATE TABLE order_line (
    order_no     VARCHAR(10)   REFERENCES orders,
    line_no      INTEGER,
    product_code VARCHAR(10)   NOT NULL REFERENCES product,
    quantity     INTEGER       NOT NULL,
    unit_price   NUMERIC(10,0) NOT NULL,       -- 受注時点の単価
    PRIMARY KEY (order_no, line_no)
);
