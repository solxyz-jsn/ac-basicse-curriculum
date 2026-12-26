package com.example.customers;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import org.springframework.stereotype.Repository;

/** コードの順に並ぶ Map に持つ */
@Repository
public class CustomerRepository {
    private final Map<String, Customer> customers = new ConcurrentSkipListMap<>();

    public List<Customer> findByName(String name) {
        return customers.values().stream().filter(c -> c.name().contains(name)).toList();
    }

    public Optional<Customer> find(String code) {
        return Optional.ofNullable(customers.get(code));
    }

    /** 同じコードがあれば、何もせず false。確認と登録の間に、ほかの人が割り込めない */
    public boolean insert(Customer customer) {
        return customers.putIfAbsent(customer.code(), customer) == null;
    }

    public boolean update(Customer customer) {
        return customers.replace(customer.code(), customer) != null;
    }

    public boolean delete(String code) {
        return customers.remove(code) != null;
    }
}
