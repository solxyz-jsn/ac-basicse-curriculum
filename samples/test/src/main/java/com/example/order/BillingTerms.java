package com.example.order;

import java.time.LocalDate;
import java.time.YearMonth;

/** 取引条件。締め日・支払日の 99 は月末を表す */
public record BillingTerms(int closingDay, int paymentDay) {
    public static final int END_OF_MONTH = 99;

    /** 受注日が属する締め日 */
    public LocalDate closingDate(LocalDate orderDate) {
        YearMonth ym = YearMonth.from(orderDate);
        LocalDate closing = dayOf(ym, closingDay);
        return orderDate.isAfter(closing) ? dayOf(ym.plusMonths(1), closingDay) : closing;
    }

    /** 締め日の翌月の支払日 */
    public LocalDate paymentDate(LocalDate orderDate) {
        YearMonth next = YearMonth.from(closingDate(orderDate)).plusMonths(1);
        return dayOf(next, paymentDay);
    }

    private static LocalDate dayOf(YearMonth ym, int day) {
        return day == END_OF_MONTH || day > ym.lengthOfMonth() ? ym.atEndOfMonth() : ym.atDay(day);
    }
}
