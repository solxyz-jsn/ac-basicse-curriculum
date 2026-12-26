package com.example.order;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Price(BigDecimal amount) {
    private static final BigDecimal TAX_RATE = new BigDecimal("0.10");

    public Price {
        Objects.requireNonNull(amount);
        if (amount.signum() < 0) throw new IllegalArgumentException("金額が負: " + amount);
    }

    /** 消費税額(円未満切り捨て) */
    public BigDecimal tax() {
        return amount.multiply(TAX_RATE).setScale(0, RoundingMode.DOWN);
    }

    public BigDecimal withTax() {
        return amount.add(tax());
    }
}
