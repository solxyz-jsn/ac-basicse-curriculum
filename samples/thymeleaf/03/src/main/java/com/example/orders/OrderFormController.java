package com.example.orders;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class OrderFormController {
    private final OrderService service;

    public OrderFormController(OrderService service) {
        this.service = service;
    }

    /** 1. 入力画面。空の OrderForm を渡す */
    @GetMapping("/orders/new")
    String input(OrderForm form) {
        return "orders/input";
    }

    /** 2. 確認画面。誤りがあれば、入力画面に戻す。BindingResult は、確かめる引数のすぐ後ろに置く */
    @PostMapping("/orders/confirm")
    String confirm(@Valid OrderForm form, BindingResult result) {
        return result.hasErrors() ? "orders/input" : "orders/confirm";
    }

    /** 確認画面の「戻る」 */
    @PostMapping(path = "/orders", params = "back")
    String back(OrderForm form) {
        return "orders/input";
    }

    /** 3. 登録。hidden の値は書き換えられるので、もう一度確かめる */
    @PostMapping("/orders")
    String register(@Valid OrderForm form, BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "orders/input";
        }
        redirect.addFlashAttribute("no", service.register(form.getCustomer(), form.getQuantity()));
        return "redirect:/orders/complete";
    }

    /** 4. 完了画面。再読み込みしても、登録は起きない */
    @GetMapping("/orders/complete")
    String complete() {
        return "orders/complete";
    }

    /** 練習用。登録されたものを見る */
    @GetMapping("/practice/orders")
    @ResponseBody
    String all() {
        return service.all().toString();
    }
}
