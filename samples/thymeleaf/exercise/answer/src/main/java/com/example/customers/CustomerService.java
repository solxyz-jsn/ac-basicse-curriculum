package com.example.customers;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import org.springframework.stereotype.Service;

/** 変更しなくてよい */
@Service
public class CustomerService {
    private final Map<String, String> customers = new ConcurrentSkipListMap<>();

    /** 同じコードがあれば、登録せずに false を返す */
    public boolean register(String code, String name) {
        return customers.putIfAbsent(code, name) == null;
    }

    public Map<String, String> all() {
        return Map.copyOf(customers);
    }
}
