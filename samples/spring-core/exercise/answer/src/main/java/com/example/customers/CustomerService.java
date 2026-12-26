package com.example.customers;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** 業務の決まり。API と画面の両方から使う */
@Service
public class CustomerService {
    private final CustomerRepository repository;
    private final CustomersProperties properties;

    public CustomerService(CustomerRepository repository, CustomersProperties properties) {
        this.repository = repository;
        this.properties = properties;
    }

    public List<Customer> search(String name) {
        return repository.findByName(name);
    }

    public Customer get(String code) {
        return repository.find(code).orElseThrow(CustomerService::notFound);
    }

    public Customer register(Customer customer) {
        checkLimit(customer);
        if (!repository.insert(customer)) {
            throw new CustomerException(HttpStatus.CONFLICT, "E102", "同じコードの得意先がすでにあります");
        }
        return customer;
    }

    public Customer change(Customer customer) {
        checkLimit(customer);
        if (!repository.update(customer)) {
            throw notFound();
        }
        return customer;
    }

    public void delete(String code) {
        if (!repository.delete(code)) {
            throw notFound();
        }
    }

    private void checkLimit(Customer customer) {
        if (customer.creditLimit() > properties.maxCreditLimit()) {
            throw new CustomerException(HttpStatus.BAD_REQUEST, "E103", "与信の上限を超えています");
        }
    }

    private static CustomerException notFound() {
        return new CustomerException(HttpStatus.NOT_FOUND, "E101", "得意先が見つかりません");
    }
}
