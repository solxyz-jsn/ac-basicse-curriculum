package com.example.orders;

import org.springframework.stereotype.Component;

/** CSV の取り込み。OrderService を使う、もう 1 つの入口 */
@Component
public class OrderImporter {
    final OrderService orderService;

    public OrderImporter(OrderService orderService) {
        this.orderService = orderService;
    }
}
