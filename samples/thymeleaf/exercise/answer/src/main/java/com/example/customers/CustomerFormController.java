package com.example.customers;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/customers")
public class CustomerFormController {
    private final CustomerService service;

    public CustomerFormController(CustomerService service) {
        this.service = service;
    }

    @GetMapping("/new")
    String input(CustomerForm form) {
        return "customers/input";
    }

    @PostMapping("/confirm")
    String confirm(@Valid CustomerForm form, BindingResult result) {
        return result.hasErrors() ? "customers/input" : "customers/confirm";
    }

    @PostMapping(params = "back")
    String back(CustomerForm form) {
        return "customers/input";
    }

    @PostMapping
    String register(@Valid CustomerForm form, BindingResult result, RedirectAttributes redirect) {
        if (!result.hasErrors() && !service.register(form.getCode(), form.getName())) {
            result.rejectValue("code", "duplicate", "このコードはすでに使われています");
        }
        if (result.hasErrors()) {
            return "customers/input";
        }
        redirect.addFlashAttribute("code", form.getCode());
        return "redirect:/customers/complete";
    }

    @GetMapping("/complete")
    String complete() {
        return "customers/complete";
    }
}
