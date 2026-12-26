package com.example.orders;

import java.time.LocalDate;
import java.util.List;

/** 検索の条件。null と空は「指定なし」。to の日は含む */
public record OrderSearch(String customerName, List<String> statuses, LocalDate from, LocalDate to) {
}
