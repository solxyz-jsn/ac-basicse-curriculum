package com.example.order;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Invoice(String invoiceNo, String customerMail, BigDecimal amount, LocalDate dueDate) {}
