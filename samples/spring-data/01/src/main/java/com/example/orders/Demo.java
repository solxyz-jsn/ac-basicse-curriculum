package com.example.orders;

import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class Demo implements CommandLineRunner {
    private final OrderMapper mapper;

    public Demo(OrderMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void run(String... args) {
        System.out.println("# 1 件読む");
        System.out.println(mapper.findByNo("A001"));
        System.out.println("# ない番号");
        System.out.println(mapper.findByNo("A999"));
        System.out.println("# 受付中のときだけ、出荷済にする");
        System.out.println("更新 " + mapper.updateStatus("A002", "RECEIVED", "SHIPPED") + " 件");

        System.out.println("# 条件なし");
        mapper.search(null, null, null).forEach(System.out::println);
        System.out.println("# 日付だけ");
        mapper.search("", LocalDate.of(2026, 12, 3), null).forEach(System.out::println);
        System.out.println("# 得意先と、状態 2 つ");
        mapper.search("C01", null, List.of("RECEIVED", "SHIPPED")).forEach(System.out::println);

        System.out.println("# ${ } に、' OR '1'='1 を渡す");
        mapper.findByStatusUnsafe("' OR '1'='1").forEach(System.out::println);
        System.out.println("# #{ } なら、ただの値として扱われる");
        mapper.search("' OR '1'='1", null, null).forEach(System.out::println);
    }
}
