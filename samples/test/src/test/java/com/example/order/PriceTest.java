package com.example.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Price:税込金額の計算")
class PriceTest {

    @Test
    @DisplayName("UT-006-01 消費税は円未満を切り捨てる")
    void taxIsRoundedDown() {
        // 準備
        Price price = new Price(new BigDecimal("1999"));

        // 実行
        BigDecimal tax = price.tax();

        // 確認
        assertThat(tax).isEqualByComparingTo("199");
    }

    @Test
    @DisplayName("UT-006-02 税込金額は本体と税額の合計")
    void withTaxAddsTax() {
        Price price = new Price(new BigDecimal("1999"));

        assertThat(price.withTax()).isEqualByComparingTo("2198");
    }

    @Test
    @DisplayName("UT-006-03 0 円は税額も 0 円")
    void zeroPrice() {
        assertThat(new Price(BigDecimal.ZERO).withTax()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("UT-006-04 負の金額は作れない")
    void negativeAmountIsRejected() {
        assertThatThrownBy(() -> new Price(new BigDecimal("-1")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("金額が負");
    }
}
