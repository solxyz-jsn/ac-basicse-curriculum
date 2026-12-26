package com.example.orders;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

/** Spring を起動しない。渡す相手を、自分で決めて作る */
class OrderServiceTest {
    private final Clock newYearEve = Clock.fixed(Instant.parse("2026-12-31T14:59:00Z"), ZoneId.of("Asia/Tokyo"));

    @Test
    void 在庫があれば_今日の日付で受け付ける() {
        OrderService service = new OrderService(product -> 3, newYearEve);

        assertThat(service.register("P001", 3)).isEqualTo("2026-12-31 に受け付けました");
    }

    @Test
    void 在庫が足りなければ断る() {
        OrderService service = new OrderService(product -> 3, newYearEve);

        assertThat(service.register("P001", 4)).isEqualTo("在庫が足りません");
    }
}
