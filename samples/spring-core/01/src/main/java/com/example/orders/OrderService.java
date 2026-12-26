package com.example.orders;

import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final StockRepository stockRepository;
    private final Clock clock;

    // 必要なものを、引数で受け取る。自分では new しない
    public OrderService(StockRepository stockRepository, Clock clock) {
        this.stockRepository = stockRepository;
        this.clock = clock;
    }

    public String register(String product, int quantity) {
        if (stockRepository.find(product) < quantity) {
            return "在庫が足りません";
        }
        return LocalDate.now(clock) + " に受け付けました";
    }
}
