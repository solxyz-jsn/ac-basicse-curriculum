package com.example.orders;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.orders.OrderRequest.Line;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Spring を起動せずに、決まりだけを境目の値で確かめる */
class OrderRequestTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @ParameterizedTest
    @CsvSource({"0, 1", "1, 0", "999, 0", "1000, 1"})
    void 数量は1から999まで(int quantity, int errors) {
        OrderRequest request = new OrderRequest("青葉商事", LocalDate.of(2026, 12, 8), null,
                List.of(new Line("P001", quantity)));

        assertThat(validator.validate(request)).hasSize(errors);
    }

    @ParameterizedTest
    @CsvSource({"2026-12-08, 1", "2026-12-09, 0"})
    void 納品日は受注日より後(LocalDate deliveryDate, int errors) {
        OrderRequest request = new OrderRequest("青葉商事", LocalDate.of(2026, 12, 8), deliveryDate,
                List.of(new Line("P001", 1)));

        assertThat(validator.validate(request)).hasSize(errors);
    }
}
