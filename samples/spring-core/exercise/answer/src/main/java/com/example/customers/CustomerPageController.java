package com.example.customers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CustomerPageController {
    private final CustomerService service;

    public CustomerPageController(CustomerService service) {
        this.service = service;
    }

    @GetMapping("/customers")
    String list(Model model) {
        model.addAttribute("customers", service.search(""));
        return "customers/list";
    }
}
