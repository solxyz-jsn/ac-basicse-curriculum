package com.example.orders;

import jakarta.persistence.EntityManagerFactory;
import java.util.List;
import java.util.function.IntSupplier;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
public class Demo implements CommandLineRunner {
    private final ClosingService service;
    private final JdbcClient db;
    private final Statistics statistics;

    public Demo(ClosingService service, JdbcClient db, EntityManagerFactory factory) {
        this.service = service;
        this.db = db;
        this.statistics = factory.unwrap(SessionFactory.class).getStatistics();
    }

    @Override
    public void run(String... args) {
        boolean time = List.of(args).contains("time");
        db.sql("""
                INSERT INTO orders (order_no, customer_code, order_date, status)
                SELECT 'B' || n, 'C01', '2026-11-30', 'SHIPPED' FROM generate_series(1, 9999) n
                """).update();
        measure("1 件ずつ", service::closeOneByOne, time);
        db.sql("UPDATE orders SET status = 'SHIPPED' WHERE status = 'CLOSED'").update();
        measure("SQL 1 つ", service::closeBySql, time);

        System.out.println("# JPA で読んだ後に、まとめて変える");
        db.sql("UPDATE orders SET status = 'SHIPPED' WHERE status = 'CLOSED'").update();
        service.readThenBulk();
    }

    private void measure(String name, IntSupplier work, boolean time) {
        statistics.clear();
        long start = System.nanoTime();
        int count = work.getAsInt();
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("# " + name);
        System.out.printf("変えた件数 %d、Hibernate が出した SQL %d 回%s%n",
                count, statistics.getPrepareStatementCount(), time ? "、" + ms + " ミリ秒" : "");
    }
}
