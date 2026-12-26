package com.example.customers;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
public class CustomerApiController {
    record RegisterRequest(
            @NotNull @Pattern(regexp = "C[0-9]{3}", message = "C と数字 3 桁で入力してください") String code,
            @NotBlank @Size(max = 20) String name,
            @NotNull @Min(0) Integer creditLimit) {
    }

    record ChangeRequest(@NotBlank @Size(max = 20) String name, @NotNull @Min(0) Integer creditLimit) {
    }

    private final CustomerService service;

    public CustomerApiController(CustomerService service) {
        this.service = service;
    }

    @GetMapping
    List<Customer> list(@RequestParam(defaultValue = "") String name) {
        return service.search(name);
    }

    @GetMapping("/{code}")
    Customer get(@PathVariable String code) {
        return service.get(code);
    }

    @PostMapping
    ResponseEntity<Customer> register(@Valid @RequestBody RegisterRequest request) {
        Customer customer = service.register(new Customer(request.code(), request.name(), request.creditLimit()));
        return ResponseEntity.created(URI.create("/api/customers/" + customer.code())).body(customer);
    }

    @PutMapping("/{code}")
    Customer change(@PathVariable String code, @Valid @RequestBody ChangeRequest request) {
        return service.change(new Customer(code, request.name(), request.creditLimit()));
    }

    @DeleteMapping("/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable String code) {
        service.delete(code);
    }
}
