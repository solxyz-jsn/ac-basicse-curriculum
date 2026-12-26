package com.example.orders;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** 1 つずつ動かし、DB に何が残ったかを出す */
@Component
public class Demo implements CommandLineRunner {
    interface Work {
        void run() throws Exception;
    }

    private final JdbcClient db;
    private final OrderService service;

    public Demo(JdbcClient db, OrderService service) {
        this.db = db;
        this.service = service;
    }

    @Override
    public void run(String... args) {
        db.sql("DROP TABLE IF EXISTS orders, audit_log").update();
        db.sql("CREATE TABLE orders (order_no TEXT PRIMARY KEY)").update();
        db.sql("CREATE TABLE audit_log (message TEXT NOT NULL)").update();

        show("記録も同じトランザクション", service::auditJoins);
        show("記録は別のトランザクション", service::auditSeparate);
        show("検査例外", service::checkedException);
        show("検査例外 + rollbackFor", service::checkedExceptionRollback);
        show("同じクラスの中から呼ぶ", service::selfCall);
        show("外から直接呼ぶ", service::registerInTransaction);
        show("中の失敗を捕まえる", service::catchInside);
    }

    private void show(String title, Work work) {
        db.sql("DELETE FROM orders").update();
        db.sql("DELETE FROM audit_log").update();
        String result = "正常に終わった";
        try {
            work.run();
        } catch (Exception e) {
            result = e.getClass().getSimpleName() + ": " + e.getMessage();
        }
        System.out.println(title);
        System.out.println("  結果: " + result);
        System.out.println("  残った受注 " + count("orders") + " 件、残った記録 " + count("audit_log") + " 件");
    }

    private long count(String table) {
        return db.sql("SELECT count(*) FROM " + table).query(Long.class).single();
    }
}
