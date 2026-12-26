package com.example.order.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TaxTest {
    @Test
    void withTax() {
        assertEquals(2178, Tax.withTax(1980));
    }
}
