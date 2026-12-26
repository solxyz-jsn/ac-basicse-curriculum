package com.example.orders;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderApiController {
    private static final Logger log = LoggerFactory.getLogger(OrderApiController.class);

    private final Warehouse warehouse;
    private final Counter registered;

    public OrderApiController(Warehouse warehouse, MeterRegistry registry) {
        this.warehouse = warehouse;
        this.registered = registry.counter("orders.registered");
    }

    @PostMapping("/api/orders")
    Map<String, String> register() {
        registered.increment();
        log.debug("受注を登録しました");
        return Map.of("result", "OK");
    }

    /** 練習用。倉庫との接続を、切れたことにする */
    @PostMapping("/practice/warehouse")
    void setWarehouse(@RequestParam boolean connected) {
        warehouse.setConnected(connected);
    }
}
