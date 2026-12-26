package com.example.orders;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** orders.* の設定。起動するときに型を変換し、値を確かめる */
@Validated
@ConfigurationProperties("orders")
public record OrdersProperties(
        @Min(1) int freeFrom,
        @Min(0) int fee,
        @NotNull URI warehouseUrl,
        @NotNull Duration timeout) {
}
