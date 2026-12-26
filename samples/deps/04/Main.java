import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;

/** 使っているものと、期限の表を突き合わせ、期限の近い順に並べる */
public class Main {
    record Row(String name, String place, LocalDate eol) {}

    // #region judge
    /** 直す準備に要る月数を引いて、始める時期を出す */
    static String judge(LocalDate today, LocalDate eol, int prepareMonths) {
        if (!eol.isAfter(today)) return "切れている(" + ChronoUnit.DAYS.between(eol, today) + " 日前)";
        LocalDate start = eol.minusMonths(prepareMonths);
        if (!start.isAfter(today)) return "もう始める時期(あと " + ChronoUnit.DAYS.between(today, eol) + " 日)";
        return start.getYear() + " 年 " + start.getMonthValue() + " 月までに始める";
    }
    // #endregion judge

    public static void main(String[] args) throws Exception {
        var today = LocalDate.parse(args.length > 0 ? args[0] : "2026-12-26");
        var eol = new HashMap<String, LocalDate>();
        for (String s : Files.readAllLines(Path.of("eol.csv")).stream().skip(1).toList()) {
            String[] c = s.split(",");
            eol.put(c[0] + " " + c[1], LocalDate.parse(c[2]));
        }
        var rows = new ArrayList<Row>();
        for (String s : Files.readAllLines(Path.of("system.csv")).stream().skip(1).toList()) {
            String[] c = s.split(",");
            rows.add(new Row(c[0] + " " + c[1], c[2], eol.get(c[0] + " " + c[1])));
        }
        rows.sort(Comparator.comparing(Row::eol));
        System.out.println("基準の日 " + today + "、準備に 9 か月かかるとする");
        for (var r : rows) {
            System.out.println("  " + r.eol() + "  " + r.name() + "(" + r.place() + ")");
            System.out.println("      " + judge(today, r.eol(), 9));
        }
    }
}
