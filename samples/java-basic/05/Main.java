import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class Main {
    /** 画面や CSV の日付文字列を読む書式。存在しない日付はエラーにする */
    static final DateTimeFormatter INPUT_DATE =
            DateTimeFormatter.ofPattern("uuuu/MM/dd").withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args) {
        BillingTerms terms = new BillingTerms(20, 99);  // 20 日締め、翌月末払い

        LocalDate ordered = LocalDate.parse("2025/01/21", INPUT_DATE);
        System.out.println(terms.closingDate(ordered));  // 2025-02-20
        System.out.println(terms.paymentDate(ordered));  // 2025-03-31

        BillingTerms endOfMonth = new BillingTerms(99, 10);  // 月末締め、翌月 10 日払い
        System.out.println(endOfMonth.closingDate(LocalDate.of(2024, 2, 10)));  // 2024-02-29

        // 「今日」は Clock から取る。テストでは固定した Clock を渡す
        Clock fixed = Clock.fixed(Instant.parse("2025-03-31T16:00:00Z"), ZoneId.of("Asia/Tokyo"));
        System.out.println(LocalDate.now(fixed));  // 2025-04-01

        // 月の範囲は [月初, 翌月初) の半開区間で判定する
        YearMonth month = YearMonth.of(2025, 1);
        LocalDateTime from = month.atDay(1).atStartOfDay();
        LocalDateTime to = month.plusMonths(1).atDay(1).atStartOfDay();  // この時刻は含まない
        LocalDateTime t = LocalDateTime.parse("2025-01-31T23:59:59.500");
        System.out.println(!t.isBefore(from) && t.isBefore(to));  // true
    }
}

/** 取引条件。締め日・支払日の 99 は月末を表す */
record BillingTerms(int closingDay, int paymentDay) {
    static final int END_OF_MONTH = 99;

    /** 受注日が属する締め日 */
    LocalDate closingDate(LocalDate orderDate) {
        YearMonth ym = YearMonth.from(orderDate);
        LocalDate closing = dayOf(ym, closingDay);
        return orderDate.isAfter(closing) ? dayOf(ym.plusMonths(1), closingDay) : closing;
    }

    /** 締め日の翌月の支払日 */
    LocalDate paymentDate(LocalDate orderDate) {
        YearMonth next = YearMonth.from(closingDate(orderDate)).plusMonths(1);
        return dayOf(next, paymentDay);
    }

    private static LocalDate dayOf(YearMonth ym, int day) {
        // 31 日締めでも 2 月は月末になるよう、月の日数を超えたら月末に寄せる
        return day == END_OF_MONTH || day > ym.lengthOfMonth() ? ym.atEndOfMonth() : ym.atDay(day);
    }
}
