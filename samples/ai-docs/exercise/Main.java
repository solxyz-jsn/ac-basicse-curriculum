import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** 総合演習の確認。設計書の言葉、決まりとテストの対応、テストが間違いを見つけるか、を調べる */
public class Main {
    interface Fee { int of(String kind, int days); }

    static final Fee RIGHT = (k, d) -> k.equals("児童") ? 0 : Math.min(d * 10, 500);
    static final Map<String, Fee> WRONG = new LinkedHashMap<>();
    static {
        WRONG.put("返す日も 1 日に数える", (k, d) -> k.equals("児童") ? 0 : Math.min((d + 1) * 10, 500));
        WRONG.put("上限がない", (k, d) -> k.equals("児童") ? 0 : d * 10);
        WRONG.put("上限が、去年の 300 円のまま", (k, d) -> k.equals("児童") ? 0 : Math.min(d * 10, 300));
        WRONG.put("51 日目に、上限を少し超える", (k, d) -> k.equals("児童") ? 0 : d > 51 ? 500 : d * 10);
        WRONG.put("児童書にも、延滞料が付く", (k, d) -> Math.min(d * 10, 500));
    }
    static void ok(boolean b, String s) { System.out.println((b ? "○ " : "× ") + s); }

    public static void main(String[] args) throws Exception {
        Path dir = Path.of(args.length > 0 ? args[0] : "answer");
        String spec = Files.readString(dir.resolve("spec.md"));
        var vague = Pattern.compile("〃|同上|適切|適宜|なるべく|原則|など|別紙|右図").matcher(spec).results().map(m -> m.group()).toList();
        ok(vague.isEmpty(), "設計書に、推測になる言葉がない " + vague);
        var rules = Pattern.compile("(?m)^\\| (E\\d+)").matcher(spec).results().map(m -> m.group(1)).toList();
        var cases = new ArrayList<String[]>();
        for (String s : Files.readAllLines(dir.resolve("cases.csv")).stream().skip(1).toList()) if (!s.isBlank()) cases.add(s.split(","));
        List<String> none = rules.stream().filter(r -> cases.stream().noneMatch(c -> c[1].equals(r))).toList();
        ok(!rules.isEmpty() && none.isEmpty(), "どの決まりにも、テストがある " + none);
        var bad = cases.stream().filter(c -> RIGHT.of(c[2], Integer.parseInt(c[3])) != Integer.parseInt(c[4])).map(c -> c[0]).toList();
        ok(bad.isEmpty(), "期待の値が正しい " + bad);
        for (var w : WRONG.entrySet())
            ok(cases.stream().anyMatch(c -> w.getValue().of(c[2], Integer.parseInt(c[3])) != Integer.parseInt(c[4])), "見つける: " + w.getKey());
    }
}
