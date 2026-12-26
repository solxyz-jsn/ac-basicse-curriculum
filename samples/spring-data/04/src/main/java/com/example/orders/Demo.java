package com.example.orders;

import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class Demo implements CommandLineRunner {
    private final OrderRepository orders;
    private final OrderMapper mapper;
    private final TransactionTemplate tx;

    public Demo(OrderRepository orders, OrderMapper mapper, TransactionTemplate tx) {
        this.orders = orders;
        this.mapper = mapper;
        this.tx = tx;
    }

    @Override
    public void run(String... args) {
        String only = args.length > 0 ? args[0] : "";
        if (only.isEmpty() || only.equals("jpa")) {
            System.out.println("# JPA: 一覧を読み、得意先の名前を出す");
            tx.executeWithoutResult(s -> print(orders.findAllByOrderByOrderNo()));
            System.out.println("# JPA: JOIN FETCH");
            tx.executeWithoutResult(s -> print(orders.findAllWithCustomer()));
        }
        if (only.isEmpty() || only.equals("mybatis")) {
            System.out.println("# MyBatis: 明細を、別の SELECT で読む");
            mapper.findAllNested().forEach(System.out::println);
            System.out.println("# MyBatis: つないで読む");
            mapper.findAllJoined().forEach(System.out::println);
        }
        if (only.isEmpty() || only.equals("limit")) {
            System.out.println("# JPA: 明細をつないで、2 件だけ読む");
            tx.executeWithoutResult(s -> orders.findWithProducts(Limit.of(2))
                    .forEach(o -> System.out.println(o.getOrderNo() + " " + o.getProducts())));
        }
    }

    private void print(List<Order> found) {
        for (Order o : found) {
            System.out.println(o.getOrderNo() + " " + o.getCustomer().getName());
        }
    }
}
