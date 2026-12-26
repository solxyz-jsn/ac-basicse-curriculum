package com.example.orders;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

public record OrderRequest(
        @NotBlank @Size(max = 20) String customer,
        @NotNull LocalDate orderDate,
        LocalDate deliveryDate,
        @NotEmpty List<@Valid Line> lines) {

    public record Line(
            @NotBlank String product,
            @NotNull @Min(1) @Max(999) Integer quantity) {
    }

    /** 2 つの項目にまたがる決まり */
    @AssertTrue(message = "納品日は、受注日より後にしてください")
    public boolean isDeliveryAfterOrder() {
        return orderDate == null || deliveryDate == null || deliveryDate.isAfter(orderDate);
    }
}
