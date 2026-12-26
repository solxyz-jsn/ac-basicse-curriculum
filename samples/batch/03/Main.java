import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 夜間バッチの順番と終わる時刻、動かす日を計算する */
public class Main {
    record Job(String name, int minutes, List<String> after) {}

    static final List<Job> NET = List.of(
            new Job("受信確認", 10, List.of()),
            new Job("受注取込", 60, List.of("受信確認")),
            new Job("在庫引当", 90, List.of("受注取込")),
            new Job("売上集計", 120, List.of("受注取込")),
            new Job("請求作成", 100, List.of("在庫引当", "売上集計")),
            new Job("会計送信", 30, List.of("売上集計")),
            new Job("日付更新", 10, List.of("請求作成", "会計送信")));

    // #region net
    /** 先に終わるべきジョブが、全部終わった時刻に始まる */
    static Map<String, LocalDateTime> ends(LocalDateTime start, String late, int delay) {
        var ends = new LinkedHashMap<String, LocalDateTime>();
        for (Job j : NET) {
            LocalDateTime begin = start;
            for (String a : j.after()) {
                if (ends.get(a).isAfter(begin)) begin = ends.get(a);
            }
            int minutes = j.minutes() + (j.name().equals(late) ? delay : 0);
            ends.put(j.name(), begin.plusMinutes(minutes));
        }
        return ends;
    }
    // #endregion net

    // #region calendar
    static final Set<LocalDate> HOLIDAYS = Set.of(
            LocalDate.of(2026, 10, 12), LocalDate.of(2026, 11, 3), LocalDate.of(2026, 11, 23),
            LocalDate.of(2026, 12, 29), LocalDate.of(2026, 12, 30), LocalDate.of(2026, 12, 31),
            LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 11));

    static boolean isBusinessDay(LocalDate d) {
        return d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY
                && !HOLIDAYS.contains(d);
    }

    /** 毎月 10 日。休みなら、次の営業日 */
    static LocalDate tenth(YearMonth m) {
        LocalDate d = m.atDay(10);
        while (!isBusinessDay(d)) d = d.plusDays(1);
        return d;
    }

    /** 月の最後の営業日 */
    static LocalDate lastBusinessDay(YearMonth m) {
        LocalDate d = m.atEndOfMonth();
        while (!isBusinessDay(d)) d = d.minusDays(1);
        return d;
    }
    // #endregion calendar

    public static void main(String[] args) {
        var start = LocalDateTime.of(2026, 12, 8, 22, 0);
        var time = DateTimeFormatter.ofPattern("M/d HH:mm");
        System.out.println("# ふだんの終わる時刻");
        ends(start, "", 0).forEach((name, end) -> System.out.println(name + "  " + end.format(time)));

        System.out.println("# 1 つが 60 分遅れたとき、最後の「日付更新」が終わる時刻");
        for (Job j : NET) {
            System.out.println(j.name() + " が遅れる → " + ends(start, j.name(), 60).get("日付更新").format(time));
        }

        System.out.println("# 動かす日");
        for (int i = 0; i < 4; i++) {
            YearMonth m = YearMonth.of(2026, 10).plusMonths(i);
            System.out.println(m + "  10 日(休みなら次): " + tenth(m)
                    + (i < 3 ? "  最後の営業日: " + lastBusinessDay(m) : ""));
        }
    }
}
