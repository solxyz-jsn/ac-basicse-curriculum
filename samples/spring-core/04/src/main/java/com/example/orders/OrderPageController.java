package com.example.orders;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** 画面。戻り値は、テンプレートの名前 */
@Controller
public class OrderPageController {
    private final OrderRepository repository;

    public OrderPageController(OrderRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/orders")
    String list(@RequestParam(defaultValue = "") String customer, Model model) {
        model.addAttribute("orders", repository.findAll(customer));
        return "orders/list";  // templates/orders/list.html
    }
}
