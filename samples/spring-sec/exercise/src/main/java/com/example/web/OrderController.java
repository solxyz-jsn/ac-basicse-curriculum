package com.example.web;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class OrderController {
    public record Order(String no, String owner, String status) {
    }

    private final Map<String, Order> orders = new ConcurrentHashMap<>(Map.of(
            "A001", new Order("A001", "sato", "受付"),
            "A002", new Order("A002", "tanaka", "受付")));

    @GetMapping("/")
    String top() {
        return "お知らせ";
    }

    @GetMapping("/orders/{no}")
    Order get(@PathVariable String no) {
        Order order = orders.get(no);
        if (order == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return order;
    }

    @PostMapping("/orders/{no}/approval")
    Order approve(@PathVariable String no) {
        return orders.computeIfPresent(no, (k, o) -> new Order(k, o.owner(), "承認済"));
    }

    @GetMapping("/reports/sales")
    String sales() {
        return "売上の一覧";
    }
}
