package com.example.orders;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class OrderPageController {
    private static final List<Order> ORDERS = List.of(
            new Order("A001", "青葉商事", LocalDate.of(2026, 12, 8), 12800, true),
            new Order("A002", "A&B <商会>", LocalDate.of(2026, 12, 9), 900, false));

    @GetMapping("/orders")
    String list(@RequestParam(defaultValue = "") String customer, Model model) {
        model.addAttribute("customer", customer);
        model.addAttribute("orders", ORDERS.stream().filter(o -> o.customer().contains(customer)).toList());
        return "orders/list";
    }

    /** th:text と th:utext の違いを見る */
    @GetMapping("/escape")
    String escape(@RequestParam String name, Model model) {
        model.addAttribute("name", name);
        return "escape";
    }
}
