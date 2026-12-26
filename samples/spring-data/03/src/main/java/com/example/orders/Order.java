package com.example.orders;

import java.time.LocalDate;
import org.seasar.doma.Entity;

@Entity
public record Order(String orderNo, String customerCode, LocalDate orderDate, String status) {
}
