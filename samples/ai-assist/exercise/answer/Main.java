import java.time.LocalDate;
import java.time.YearMonth;

public class Main {
    static LocalDate generated(LocalDate ordered, int closingDay) {
        if (closingDay == 99) {
            closingDay = 31;
        }
        if (ordered.getDayOfMonth() < closingDay) {
            return LocalDate.of(ordered.getYear(), ordered.getMonthValue(), closingDay);
        }
        return LocalDate.of(ordered.getYear(), ordered.getMonthValue() + 1, closingDay);
    }

    static LocalDate closingDate(LocalDate ordered, int closingDay) {
        if (closingDay != 99 && (closingDay < 1 || closingDay > 28)) {
            throw new IllegalArgumentException("締め日は 1〜28 か 99 です: " + closingDay);
        }
        YearMonth month = YearMonth.from(ordered);
        if (closingDay == 99) {
            return month.atEndOfMonth();
        }
        if (ordered.getDayOfMonth() > closingDay) {
            month = month.plusMonths(1);
        }
        return month.atDay(closingDay);
    }

    interface Method {
        LocalDate of(LocalDate ordered, int closingDay);
    }

    static String run(Method method, String ordered, int closingDay) {
        try {
            return method.of(LocalDate.parse(ordered), closingDay).toString();
        } catch (RuntimeException e) {
            return e.getClass().getSimpleName();
        }
    }

    static void check(String why, String ordered, int closingDay, String expected) {
        String before = run(Main::generated, ordered, closingDay);
        String after = run(Main::closingDate, ordered, closingDay);
        System.out.println(why + ": " + ordered + " 締め日 " + closingDay + " 期待 " + expected
                + " | 元 " + (before.equals(expected) ? "OK" : before)
                + " | 直した後 " + (after.equals(expected) ? "OK" : after));
    }

    public static void main(String[] args) {
        check("締め日の前日", "2026-10-19", 20, "2026-10-20");
        check("締め日ちょうど", "2026-10-20", 20, "2026-10-20");
        check("締め日の翌日", "2026-10-21", 20, "2026-11-20");
        check("12 月をまたぐ", "2026-12-21", 20, "2027-01-20");
        check("30 日の月の月末締め", "2026-11-05", 99, "2026-11-30");
        check("2 月の月末締め", "2027-02-05", 99, "2027-02-28");
        check("うるう年の月末締め", "2028-02-05", 99, "2028-02-29");
        check("月末締めで、月末ちょうど", "2026-10-31", 99, "2026-10-31");
        check("締め日 1", "2026-10-01", 1, "2026-10-01");
        check("締め日 28", "2027-02-28", 28, "2027-02-28");
        check("締め日 0 は誤り", "2026-10-05", 0, "IllegalArgumentException");
        check("締め日 29 は誤り", "2026-10-05", 29, "IllegalArgumentException");
    }
}
