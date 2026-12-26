package com.example.web;

import com.example.web.OrderService.Order;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping("/orders/{no}")
    Order get(@PathVariable String no, Authentication user) {
        return service.find(no, user);
    }

    @PostMapping("/orders/{no}/approval")
    Order approve(@PathVariable String no) {
        return service.approve(no);
    }

    /** 後から足した。SecurityConfig には書いていない */
    @GetMapping("/reports/sales")
    String sales() {
        return "売上の一覧";
    }
}
