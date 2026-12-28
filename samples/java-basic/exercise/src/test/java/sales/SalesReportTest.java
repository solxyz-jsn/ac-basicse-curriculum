package sales;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SalesReportTest {
    @Test
    @DisplayName("税込の 1 円未満は切り捨てる")
    void withTaxRoundsDown() {
        // 2265 × 1.10 = 2491.5
        assertThat(SalesReport.withTax(new BigDecimal("2265"))).isEqualByComparingTo("2491");
    }

    // ここに、自分のテストを足す(月末、0 件、不正な行など)
}
