package com.example.api;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;

/** 練習用。DB の代わりに、メモリーに持つ */
@Component
public class OrderStore {
    private final Map<Integer, Order> orders = new ConcurrentSkipListMap<>();
    private final AtomicInteger lastId = new AtomicInteger();

    public OrderStore() {
        add("C01", 3);
        add("C02", 1);
        add("C01", 5);
        save(orders.get(2).withStatus("SHIPPED"));
    }

    public Order add(String customerCode, int quantity) {
        return save(new Order(lastId.incrementAndGet(), customerCode, quantity, "RECEIVED"));
    }

    public Order save(Order order) {
        orders.put(order.id(), order);
        return order;
    }

    public Order find(int id) {
        Order order = orders.get(id);
        if (order == null) {
            throw new ApiException(404, "ORDER_NOT_FOUND", "受注が見つかりません");
        }
        return order;
    }

    public List<Order> all() {
        return List.copyOf(orders.values());
    }
}
