package com.example.orders;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    @GetMapping("/orders")
    String orders() {
        return "orders/list";
    }

    @GetMapping("/customers")
    String customers() {
        return "customers/list";
    }
}
