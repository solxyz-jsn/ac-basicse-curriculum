package com.example.orders;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Repository;

/** DB の代わりに、メモリーに持つ。止めると消える */
@Repository
public class OrderRepository {
    private final Map<Long, Order> orders = new ConcurrentSkipListMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public OrderRepository() {
        insert("青葉商事", 3);
        insert("若松工業", 1);
    }

    public List<Order> findAll(String customer) {
        return orders.values().stream().filter(o -> o.customer().contains(customer)).toList();
    }

    public Optional<Order> findById(long id) {
        return Optional.ofNullable(orders.get(id));
    }

    public Order insert(String customer, int quantity) {
        Order order = new Order(nextId.getAndIncrement(), customer, quantity);
        orders.put(order.id(), order);
        return order;
    }

    /** あれば書き換えて返す。なければ空 */
    public Optional<Order> update(Order order) {
        return Optional.ofNullable(orders.computeIfPresent(order.id(), (id, old) -> order));
    }

    public boolean delete(long id) {
        return orders.remove(id) != null;
    }
}
