package com.example.orders;

import java.time.LocalDate;

public record Order(String no, String customer, LocalDate orderDate, int amount, boolean shipped) {
}
