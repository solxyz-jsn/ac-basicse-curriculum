package com.example.orders;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

/** 名前から HealthIndicator を除いた warehouse が、項目の名前になる */
@Component
public class WarehouseHealthIndicator implements HealthIndicator {
    private final Warehouse warehouse;

    public WarehouseHealthIndicator(Warehouse warehouse) {
        this.warehouse = warehouse;
    }

    @Override
    public Health health() {
        return warehouse.isConnected()
                ? Health.up().build()
                : Health.down().withDetail("reason", "倉庫システムに接続できません").build();
    }
}
