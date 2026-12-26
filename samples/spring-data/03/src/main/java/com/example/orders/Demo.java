package com.example.orders;

import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class Demo implements CommandLineRunner {
    private final OrderDao dao;
    private final OrderQuery query;

    public Demo(OrderDao dao, OrderQuery query) {
        this.dao = dao;
        this.query = query;
    }

    @Override
    public void run(String... args) {
        System.out.println("# Doma: 得意先だけ");
        dao.search("C01", null).forEach(System.out::println);
        System.out.println("# Doma: 日付だけ");
        dao.search(null, LocalDate.of(2026, 12, 3)).forEach(System.out::println);
        System.out.println("# Doma: 条件なし");
        dao.search(null, null).forEach(System.out::println);
        System.out.println("# JdbcClient: 集計");
        query.summarize(LocalDate.of(2026, 12, 1)).forEach(System.out::println);
    }
}
