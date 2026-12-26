package com.example.orders;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderApiController {
    record CancelRequest(@NotBlank String reason) {
    }

    private final OrderService service;

    public OrderApiController(OrderService service) {
        this.service = service;
    }

    // try-catch は 1 つもない。うまくいった場合だけを書く
    @PostMapping("/api/orders/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void cancel(@PathVariable long id, @Valid @RequestBody CancelRequest request) {
        service.cancel(id, request.reason());
    }
}
