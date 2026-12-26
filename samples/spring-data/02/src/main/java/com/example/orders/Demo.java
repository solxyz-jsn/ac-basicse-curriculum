package com.example.orders;

import java.time.LocalDate;
import org.hibernate.LazyInitializationException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Component;

@Component
public class Demo implements CommandLineRunner {
    private final OrderService service;
    private final OrderRepository orders;

    public Demo(OrderService service, OrderRepository orders) {
        this.service = service;
        this.orders = orders;
    }

    @Override
    public void run(String... args) {
        System.out.println("# 同じトランザクションで、2 回読む");
        service.readTwice("A001");

        System.out.println("# 変えるだけで、保存される");
        service.ship("A001");

        System.out.println("# トランザクションがないと、変えても保存されない");
        service.shipWithoutTransaction("A003");
        System.out.println("DB の値: " + service.find("A003"));

        System.out.println("# 名前から作られる SQL");
        orders.findByStatusAndOrderDateGreaterThanEqualOrderByOrderNo("RECEIVED", LocalDate.of(2026, 12, 2))
                .forEach(System.out::println);

        System.out.println("# 自分で書いた JPQL");
        orders.searchByCustomerName("青葉%").forEach(System.out::println);

        System.out.println("# トランザクションの外で、得意先の名前を読む");
        Order order = service.find("A003");
        try {
            System.out.println(order.getCustomer().getName());
        } catch (LazyInitializationException e) {
            System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        System.out.println("# 2 人が同じ版を読み、順に保存する");
        Order a = service.find("A003");
        Order b = service.find("A003");
        a.ship();
        orders.save(a);
        b.ship();
        try {
            orders.save(b);
        } catch (ObjectOptimisticLockingFailureException e) {
            System.out.println(e.getClass().getSimpleName());
        }
    }
}
