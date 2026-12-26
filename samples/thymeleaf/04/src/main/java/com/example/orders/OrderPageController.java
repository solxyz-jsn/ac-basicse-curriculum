package com.example.orders;

import java.sql.Timestamp;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class OrderPageController {
    private static final List<Order> ORDERS = List.of(
            new Order("A001", "青葉商事", Timestamp.valueOf("2026-12-08 00:00:00"), 12800),
            new Order("A002", "A&B <商会>", Timestamp.valueOf("2026-12-09 00:00:00"), 900));

    @GetMapping("/orders")
    String list(Model model) {
        model.addAttribute("orders", ORDERS);
        return "orders/list";  // /WEB-INF/jsp/orders/list.jsp
    }

    @GetMapping("/escape")
    String escape(@RequestParam String name, Model model) {
        model.addAttribute("name", name);
        return "escape";
    }

    @GetMapping("/scriptlet")
    String scriptlet(Model model) {
        model.addAttribute("orders", ORDERS);
        return "scriptlet";
    }
}
