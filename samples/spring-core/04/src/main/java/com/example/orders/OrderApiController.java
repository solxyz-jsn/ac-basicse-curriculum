package com.example.orders;

import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** API。戻り値が、そのまま JSON になる */
@RestController
@RequestMapping("/api/orders")
public class OrderApiController {
    private final OrderRepository repository;

    public OrderApiController(OrderRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    List<Order> list(@RequestParam(defaultValue = "") String customer) {
        return repository.findAll(customer);
    }

    @GetMapping("/{id}")
    ResponseEntity<Order> get(@PathVariable long id) {
        return ResponseEntity.of(repository.findById(id));  // なければ 404
    }

    @PostMapping
    ResponseEntity<Order> create(@RequestBody OrderRequest request) {
        Order order = repository.insert(request.customer(), request.quantity());
        return ResponseEntity.created(URI.create("/api/orders/" + order.id())).body(order);  // 201
    }

    @PutMapping("/{id}")
    ResponseEntity<Order> update(@PathVariable long id, @RequestBody OrderRequest request) {
        return ResponseEntity.of(repository.update(new Order(id, request.customer(), request.quantity())));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable long id) {
        return repository.delete(id)
                ? ResponseEntity.noContent().build()  // 204
                : ResponseEntity.notFound().build();
    }
}
