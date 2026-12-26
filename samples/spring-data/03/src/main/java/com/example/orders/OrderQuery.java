package com.example.orders;

import java.time.LocalDate;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** 部品を足さず、Spring の JdbcClient だけで書く */
@Repository
public class OrderQuery {
    public record Summary(String name, long orders, long quantity) {
    }

    private final JdbcClient db;

    public OrderQuery(JdbcClient db) {
        this.db = db;
    }

    public List<Summary> summarize(LocalDate from) {
        return db.sql("""
                SELECT c.name, count(DISTINCT o.order_no) AS orders, sum(l.quantity) AS quantity
                FROM orders o
                JOIN customers c ON c.code = o.customer_code
                JOIN order_lines l ON l.order_no = o.order_no
                WHERE o.order_date >= :from AND o.status <> 'CANCELED'
                GROUP BY c.name
                ORDER BY quantity DESC
                """)
                .param("from", from)
                .query(Summary.class)
                .list();
    }
}
