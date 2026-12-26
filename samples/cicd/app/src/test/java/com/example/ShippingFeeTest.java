package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ShippingFeeTest {
    private final ShippingFee fee = new ShippingFee();

    @Test
    void 五千円から無料() {
        assertEquals(600, fee.calc(4_999, "東京"));
        assertEquals(0, fee.calc(5_000, "東京"));
    }

    @Test
    void 離島は五百円を足す() {
        assertEquals(1_100, fee.calc(1_000, "離島"));
    }
}
