package com.example.orders;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "orders.fee=900")
class OrdersPropertiesTest {
    @Autowired
    OrdersProperties orders;

    @Test
    void テストで渡した値が_ファイルの値に勝つ() {
        assertThat(orders).isEqualTo(
                new OrdersProperties(10000, 900, URI.create("http://localhost:9000"), Duration.ofSeconds(3)));
    }
}
