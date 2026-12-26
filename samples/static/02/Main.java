import java.util.List;

/** SonarQube の「品質ゲート」の考え方をまねる。新しく書いた所だけを、合格の条件にする */
public class Main {
    record Issue(String file, int line, String kind, boolean fresh) {}
    record Change(String name, List<Issue> added, int newLines, int coveredNewLines) {}

    static final int OLD_ISSUES = 3_000;

    // #region gate
    /** 全部を条件にする場合 */
    static boolean passAll(Change c) {
        return OLD_ISSUES + c.added().size() == 0;
    }

    /** 新しく書いた所だけを条件にする場合 */
    static List<String> gate(Change c) {
        var ng = new java.util.ArrayList<String>();
        long bugs = c.added().stream().filter(Issue::fresh).count();
        if (bugs > 0) ng.add("新しい指摘が " + bugs + " 件");
        int coverage = c.newLines() == 0 ? 100 : c.coveredNewLines() * 100 / c.newLines();
        if (coverage < 80) ng.add("新しい行のうち、テストが通ったのは " + coverage + "%(80% 以上)");
        return ng;
    }
    // #endregion gate

    public static void main(String[] args) {
        var bug = new Issue("OrderService.java", 12, "== で文字を比べた", true);
        var changes = List.of(
                new Change("A 40 行を足した。テストあり", List.of(), 40, 36),
                new Change("B 40 行を足した。== で比べた所がある", List.of(bug), 40, 36),
                new Change("C 40 行を足した。テストなし", List.of(), 40, 0),
                new Change("D 文書だけを直した", List.of(), 0, 0));
        System.out.println("古い指摘: " + OLD_ISSUES + " 件");
        for (var c : changes) {
            var ng = gate(c);
            System.out.println(c.name());
            System.out.println("  全部を条件にする: " + (passAll(c) ? "合格" : "不合格"));
            System.out.println("  新しい所だけ:     " + (ng.isEmpty() ? "合格" : "不合格 " + String.join("、", ng)));
        }
        System.out.println("毎月 100 か所を直しながら触ると、古い指摘がなくなるまで " + OLD_ISSUES / 100 + " か月");
    }
}
