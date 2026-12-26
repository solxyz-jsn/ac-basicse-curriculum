package com.example.order;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ShippingFee:送料")
class ShippingFeeTest {

    @Test
    @DisplayName("UT-030-01 5,000 円以上・離島は 1,000 円")
    void freeButRemote() {
        assertThat(ShippingFee.calculate(5000, true)).isEqualTo(1000);
    }

    @Test
    @DisplayName("UT-030-02 5,000 円未満・離島以外は 500 円")
    void normal() {
        assertThat(ShippingFee.calculate(4999, false)).isEqualTo(500);
    }
}
