package com.example.orders;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderRepository orders;

    public OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    /** 2 回読む */
    @Transactional(readOnly = true)
    public void readTwice(String orderNo) {
        Order a = orders.findById(orderNo).orElseThrow();
        Order b = orders.findById(orderNo).orElseThrow();
        System.out.println("同じオブジェクトか: " + (a == b));
    }

    /** save を呼んでいない */
    @Transactional
    public void ship(String orderNo) {
        Order order = orders.findById(orderNo).orElseThrow();
        order.ship();
        System.out.println("メソッドの終わり");
    }

    /** トランザクションがない */
    public void shipWithoutTransaction(String orderNo) {
        Order order = orders.findById(orderNo).orElseThrow();
        order.ship();
        System.out.println("メソッドの終わり: " + order);
    }

    public Order find(String orderNo) {
        return orders.findById(orderNo).orElseThrow();
    }
}
