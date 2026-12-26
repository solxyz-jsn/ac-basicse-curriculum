package com.example.customers;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("customers")
public record CustomersProperties(@Min(1) int maxCreditLimit) {
}
