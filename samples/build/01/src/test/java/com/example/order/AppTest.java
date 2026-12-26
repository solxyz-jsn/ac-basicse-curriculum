package com.example.order;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AppTest {
    @Test
    @DisplayName("税込金額は 1 円未満を切り捨てる")
    void withTax() {
        assertEquals(2178, App.withTax(1980));
        assertEquals(108, App.withTax(99));
    }
}
