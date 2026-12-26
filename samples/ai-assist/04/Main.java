import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Main {
    // #region short
    /** 一言だけの依頼から、出てきそうなコード */
    static LocalDate shipDateShort(LocalDateTime ordered) {
        return ordered.toLocalDate().plusDays(1);
    }
    // #endregion short

    // #region full
    /** 決まりと例を渡した依頼から、出てきそうなコード */
    static LocalDate shipDate(LocalDateTime ordered, Set<LocalDate> holidays) {
        LocalDate accepted = ordered.toLocalDate();
        boolean late = !ordered.toLocalTime().isBefore(LocalTime.of(15, 0));
        if (late || !isBusinessDay(accepted, holidays)) {
            accepted = nextBusinessDay(accepted, holidays);
        }
        return nextBusinessDay(accepted, holidays);
    }

    static LocalDate nextBusinessDay(LocalDate date, Set<LocalDate> holidays) {
        LocalDate next = date.plusDays(1);
        while (!isBusinessDay(next, holidays)) {
            next = next.plusDays(1);
        }
        return next;
    }

    static boolean isBusinessDay(LocalDate date, Set<LocalDate> holidays) {
        return date.getDayOfWeek() != DayOfWeek.SATURDAY
                && date.getDayOfWeek() != DayOfWeek.SUNDAY
                && !holidays.contains(date);
    }
    // #endregion full

    public static void main(String[] args) {
        Set<LocalDate> holidays = LocalDate.of(2026, 12, 29).datesUntil(LocalDate.of(2027, 1, 4))
                .collect(Collectors.toSet());
        Map<String, String> cases = new LinkedHashMap<>();
        cases.put("2026-12-08T14:59", "2026-12-09");
        cases.put("2026-12-08T15:00", "2026-12-10");
        cases.put("2026-12-11T10:00", "2026-12-14");
        cases.put("2026-12-12T16:00", "2026-12-15");
        cases.put("2026-12-28T10:00", "2027-01-04");

        cases.forEach((in, expected) -> {
            LocalDateTime ordered = LocalDateTime.parse(in);
            System.out.println(ordered + " 期待 " + expected
                    + " | 一言 " + mark(shipDateShort(ordered), expected)
                    + " | 決まりと例 " + mark(shipDate(ordered, holidays), expected));
        });
    }

    static String mark(LocalDate actual, String expected) {
        return actual + (actual.toString().equals(expected) ? " OK" : " NG");
    }
}
