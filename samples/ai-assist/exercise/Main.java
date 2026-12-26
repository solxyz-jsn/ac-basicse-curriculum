import java.time.LocalDate;

public class Main {
    static LocalDate closingDate(LocalDate ordered, int closingDay) {
        // 月末締めの場合は 31 日とする
        if (closingDay == 99) {
            closingDay = 31;
        }
        // 締め日前なら当月、締め日を過ぎていれば翌月
        if (ordered.getDayOfMonth() < closingDay) {
            return LocalDate.of(ordered.getYear(), ordered.getMonthValue(), closingDay);
        }
        return LocalDate.of(ordered.getYear(), ordered.getMonthValue() + 1, closingDay);
    }

    static void check(String ordered, int closingDay, String expected) {
        String actual;
        try {
            actual = closingDate(LocalDate.parse(ordered), closingDay).toString();
        } catch (RuntimeException e) {
            actual = e.getClass().getSimpleName();
        }
        System.out.println((actual.equals(expected) ? "OK " : "NG ") + ordered + " 締め日 " + closingDay
                + " → " + actual + (actual.equals(expected) ? "" : "(期待 " + expected + ")"));
    }

    public static void main(String[] args) {
        // AI が付けてきた確認
        check("2026-10-05", 20, "2026-10-20");
        check("2026-10-25", 20, "2026-11-20");
        check("2026-10-05", 99, "2026-10-31");
        // ここに、自分のケースを足す
    }
}
