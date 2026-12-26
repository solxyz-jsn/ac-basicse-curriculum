package com.example.orders;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final List<String> orders = new CopyOnWriteArrayList<>();

    /** 登録して、受注番号を返す */
    public synchronized String register(String customer, int quantity) {
        orders.add(customer + " " + quantity + " 個");
        return "A%03d".formatted(orders.size());
    }

    public List<String> all() {
        return List.copyOf(orders);
    }
}
