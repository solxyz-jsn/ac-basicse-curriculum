package sales;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SalesReportTest {
    static final String HEADER = "商品コード,単価,数量,受注日";

    @Test
    @DisplayName("税込の 1 円未満は切り捨てる")
    void withTaxRoundsDown() {
        // 2265 × 1.10 = 2491.5
        assertThat(SalesReport.withTax(new BigDecimal("2265"))).isEqualByComparingTo("2491");
    }

    @Test
    @DisplayName("月末と翌月 1 日は、別の月に入る")
    void splitsAtMonthEnd() {
        var result = SalesReport.aggregate(List.of(HEADER, "A001,100,1,2026-11-30", "A001,200,1,2026-12-01"));

        assertThat(result.totals()).containsOnlyKeys(YearMonth.of(2026, 11), YearMonth.of(2026, 12));
        assertThat(result.totals().get(YearMonth.of(2026, 11))).isEqualByComparingTo("100");
    }

    @Test
    @DisplayName("丸めるのは月の合計で 1 回だけ。明細ごとに丸めない")
    void roundsOncePerMonth() {
        var result = SalesReport.aggregate(List.of(HEADER, "D004,5,1,2026-11-01", "D004,5,1,2026-11-02"));

        // 10 × 1.10 = 11。明細ごとに切り捨てると、5 + 5 = 10 になってしまう
        assertThat(SalesReport.withTax(result.totals().get(YearMonth.of(2026, 11)))).isEqualByComparingTo("11");
    }

    @Test
    @DisplayName("明細が 0 件なら、売上も、不正な行もない")
    void empty() {
        var result = SalesReport.aggregate(List.of(HEADER));

        assertThat(result.totals()).isEmpty();
        assertThat(result.badLines()).isEmpty();
    }

    @ParameterizedTest
    @DisplayName("不正な行は、行番号と理由を残して集計から外す")
    @CsvSource(delimiter = '|', value = {
        "C003,abc,2,2026-11-15    | 単価が数ではない",
        "C003,0,2,2026-11-15      | 単価が 0 以下",
        "C003,450,,2026-11-15     | 数量が整数ではない",
        "C003,450,0,2026-11-15    | 数量が 1 未満",
        "C003,450,1,2026-11-31    | 受注日が正しくない",
        "C003,450                 | 列が 4 つではない"
    })
    void badLine(String line, String reason) {
        var result = SalesReport.aggregate(List.of(HEADER, line, "A001,100,1,2026-11-30"));

        assertThat(result.badLines()).singleElement().satisfies(b -> {
            assertThat(b.number()).isEqualTo(2);
            assertThat(b.reason()).startsWith(reason);
        });
        assertThat(result.totals()).hasSize(1);
    }
}
