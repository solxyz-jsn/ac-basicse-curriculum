package com.example.orders;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 出荷済の受注を、締め済にする。3 つの書き方 */
@Service
public class ClosingService {
    private final OrderRepository orders;
    private final JdbcClient db;

    public ClosingService(OrderRepository orders, JdbcClient db) {
        this.orders = orders;
        this.db = db;
    }

    // #region ways
    /** 全部読んで、1 件ずつ変える */
    @Transactional
    public int closeOneByOne() {
        var found = orders.findByStatus("SHIPPED");
        found.forEach(Order::close);
        return found.size();
    }

    /** SQL 1 つで、まとめて変える */
    @Transactional
    public int closeBySql() {
        return db.sql("UPDATE orders SET status = 'CLOSED' WHERE status = 'SHIPPED'").update();
    }
    // #endregion ways

    // #region stale
    /** JPA で読んだ後に、まとめて変えると */
    @Transactional
    public void readThenBulk() {
        Order order = orders.findById("A002").orElseThrow();
        System.out.println("まとめて変えた件数: " + orders.closeAll());
        System.out.println("手元のオブジェクト: " + order.getStatus());
        System.out.println("もう一度 findById: " + orders.findById("A002").orElseThrow().getStatus());
        System.out.println("DB の値:           "
                + db.sql("SELECT status FROM orders WHERE order_no = 'A002'").query(String.class).single());
    }
    // #endregion stale
}
