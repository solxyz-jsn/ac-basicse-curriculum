import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** 設計書から作ったテストが、間違いを見つけられるかを調べる。cases-draft.csv は「AI が作りそうなもの」として、教材用に書いた例 */
public class Main {
    interface Fee { String of(LocalTime start, int minutes); }

    // #region fee
    static String fee(LocalTime start, int minutes) {
        if (minutes > 240) return "受け付けない";
        int sum = 0;
        for (int m = 0; m < minutes; m += 30) {
            sum += start.plusMinutes(m).isBefore(LocalTime.of(18, 0)) ? 500 : 600;
        }
        return "" + sum;
    }
    // #endregion fee

    // #region mutants
    /** わざと 1 か所ずつ間違えたもの。どれも、もっともらしい */
    static final Map<String, Fee> WRONG = new LinkedHashMap<>();
    static {
        WRONG.put("30 分に満たない分を、切り捨てる", (s, m) -> m > 240 ? "受け付けない" : sum(s, m / 30, false, false));
        WRONG.put("18:00 ちょうどを、昼の料金にする", (s, m) -> m > 240 ? "受け付けない" : sum(s, (m + 29) / 30, true, false));
        WRONG.put("始まりの時刻だけで、全部の料金を決める", (s, m) -> m > 240 ? "受け付けない" : sum(s, (m + 29) / 30, false, true));
        WRONG.put("4 時間ちょうどを、断る", (s, m) -> m >= 240 ? "受け付けない" : fee(s, m));
        WRONG.put("4 時間 30 分まで、受け付ける", (s, m) -> m > 270 ? "受け付けない" : sum(s, (m + 29) / 30, false, false));
    }
    // #endregion mutants
    static String sum(LocalTime start, int slots, boolean strict, boolean byStart) {
        int sum = 0;
        for (int i = 0; i < slots; i++) {
            LocalTime t = byStart ? start : start.plusMinutes(30L * i);
            sum += (strict ? t.isAfter(LocalTime.of(18, 0)) : !t.isBefore(LocalTime.of(18, 0))) ? 600 : 500;
        }
        return "" + sum;
    }

    record Case(String id, String rule, LocalTime start, int minutes, String want) {}
    static List<Case> read(String file) throws Exception {
        var out = new ArrayList<Case>();
        for (String s : Files.readAllLines(Path.of(file)).stream().skip(1).toList()) {
            String[] c = s.split(",");
            out.add(new Case(c[0], c[1], LocalTime.parse(c[2]), Integer.parseInt(c[3]), c[4]));
        }
        return out;
    }

    public static void main(String[] args) throws Exception {
        var rules = Pattern.compile("(?m)^\\| (R\\d+)").matcher(Files.readString(Path.of("spec.md"))).results().map(m -> m.group(1)).toList();
        for (String file : List.of("cases-draft.csv", "cases.csv")) {
            var cases = read(file);
            System.out.println("# " + file + "(" + cases.size() + " 件)");
            System.out.println("  決まりごとの件数 " + rules.stream().map(r -> r + ":" + cases.stream().filter(c -> c.rule().equals(r)).count()).toList());
            System.out.println("  作ったコードで通る " + cases.stream().filter(c -> fee(c.start(), c.minutes()).equals(c.want())).count() + " 件");
            int found = 0;
            for (var w : WRONG.entrySet()) {
                var hit = cases.stream().filter(c -> !w.getValue().of(c.start(), c.minutes()).equals(c.want())).map(Case::id).toList();
                if (!hit.isEmpty()) found++;
                System.out.println("  " + (hit.isEmpty() ? "× 見逃す  " : "○ 見つける ") + w.getKey() + (hit.isEmpty() ? "" : " " + hit));
            }
            System.out.println("  間違い " + WRONG.size() + " 種類のうち、見つけたのは " + found);
        }
    }
}
