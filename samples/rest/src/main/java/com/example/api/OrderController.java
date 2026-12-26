package com.example.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {
    public record OrderRequest(
            @NotBlank String customerCode,
            @NotNull @Min(1) @Max(999) Integer quantity) {
    }

    private final OrderStore store;

    public OrderController(OrderStore store) {
        this.store = store;
    }

    /** 絞り込みは ? の後ろ。0 件でも 200 */
    @GetMapping("/orders")
    List<Order> list(@RequestParam(defaultValue = "") String status) {
        return store.all().stream().filter(o -> status.isEmpty() || o.status().equals(status)).toList();
    }

    @GetMapping("/orders/{id}")
    Order get(@PathVariable int id) {
        return store.find(id);
    }

    /** 得意先に属する受注 */
    @GetMapping("/customers/{code}/orders")
    List<Order> ofCustomer(@PathVariable String code) {
        return store.all().stream().filter(o -> o.customerCode().equals(code)).toList();
    }

    @PostMapping("/orders")
    ResponseEntity<Order> create(@Valid @RequestBody OrderRequest request) {
        Order order = store.add(request.customerCode(), request.quantity());
        return ResponseEntity.created(URI.create("/orders/" + order.id())).body(order);
    }

    /** 「取り消す」は、取消という記録を作ること、と考える */
    @PostMapping("/orders/{id}/cancellation")
    Order cancel(@PathVariable int id) {
        Order order = store.find(id);
        if (order.status().equals("SHIPPED")) {
            throw new ApiException(409, "ALREADY_SHIPPED", "出荷済のため、取り消せません");
        }
        return store.save(order.withStatus("CANCELED"));
    }

    /** 時間のかかる処理は、受け付けたことだけを返す */
    @PostMapping("/exports")
    ResponseEntity<Void> export() {
        return ResponseEntity.accepted().location(URI.create("/exports/1")).build();
    }

    // #region bad
    record Result(String result, String message) {
    }

    /** 悪い例: 何が起きても 200 */
    @GetMapping("/bad/getOrder")
    Object getOrder(@RequestParam int id) {
        try {
            return store.find(id);
        } catch (ApiException e) {
            return new Result("NG", e.getMessage());
        }
    }
    // #endregion bad
}
