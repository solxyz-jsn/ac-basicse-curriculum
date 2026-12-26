package com.example.orders;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    private final Map<Long, String> statuses = new ConcurrentHashMap<>(Map.of(1L, "受付", 2L, "出荷済"));

    public void cancel(long id, String reason) {
        String status = statuses.get(id);
        if (status == null) {
            throw new OrderException(HttpStatus.NOT_FOUND, "E007", "受注が見つかりません");
        }
        if (!status.equals("受付")) {
            throw new OrderException(HttpStatus.CONFLICT, "E005", "この受注は取り消せません");
        }
        if (reason.equals("db")) {
            // 予想していない失敗の代わり。本物なら、DB のドライバーなどが投げる
            throw new IllegalStateException("connection refused: jdbc:postgresql://10.0.0.12:5432/orders");
        }
        statuses.put(id, "取消");
    }
}
