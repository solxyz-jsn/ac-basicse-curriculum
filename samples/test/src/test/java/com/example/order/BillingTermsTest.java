package com.example.order;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("BillingTerms:締め日と支払日")
class BillingTermsTest {

    @ParameterizedTest(quoteTextArguments = false, name = "{0} 締め日={1} 支払日={2} 受注日={3} → 締め {4} / 支払 {5}")
    @CsvSource(delimiter = '|', textBlock = """
            # ケース ID  | 締め日 | 支払日 | 受注日     | 締め日(期待) | 支払日(期待)
            UT-015-01    | 20     | 99     | 2025-01-20 | 2025-01-20   | 2025-02-28
            UT-015-02    | 20     | 99     | 2025-01-21 | 2025-02-20   | 2025-03-31
            UT-015-03    | 99     | 10     | 2024-02-10 | 2024-02-29   | 2024-03-10
            UT-015-04    | 99     | 10     | 2025-12-31 | 2025-12-31   | 2026-01-10
            UT-015-05    | 31     | 31     | 2025-02-01 | 2025-02-28   | 2025-03-31
            UT-015-06    | 99     | 99     | 2025-01-31 | 2025-01-31   | 2025-02-28
            """)
    @DisplayName("締め日と支払日を求める")
    void closingAndPayment(String caseId, int closingDay, int paymentDay, LocalDate orderDate,
                           LocalDate expectedClosing, LocalDate expectedPayment) {
        BillingTerms terms = new BillingTerms(closingDay, paymentDay);

        assertThat(terms.closingDate(orderDate)).isEqualTo(expectedClosing);
        assertThat(terms.paymentDate(orderDate)).isEqualTo(expectedPayment);
    }
}
