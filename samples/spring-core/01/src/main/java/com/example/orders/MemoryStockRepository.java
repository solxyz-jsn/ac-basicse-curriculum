package com.example.orders;

import java.util.Map;
import org.springframework.stereotype.Repository;

@Repository
public class MemoryStockRepository implements StockRepository {
    private final Map<String, Integer> stock = Map.of("P001", 10);

    @Override
    public int find(String product) {
        return stock.getOrDefault(product, 0);
    }
}
