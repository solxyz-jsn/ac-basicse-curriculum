import java.util.ArrayList;
import java.util.List;

/** 部品の更新を、版の番号で分け、PR のまとめ方をまねる(名前と版は、説明のための例) */
public class Main {
    record Update(String name, String from, String to, int daysOld, boolean security) {
        // #region kind
        /** 1.2.3 の、どの数字が変わったか */
        String kind() {
            String[] a = from.split("\\."), b = to.split("\\.");
            if (!a[0].equals(b[0])) return "major";
            if (!a[1].equals(b[1])) return "minor";
            return "patch";
        }
        // #endregion kind
    }

    static final List<Update> UPDATES = List.of(
            new Update("lib-json", "2.15.2", "2.15.4", 30, false),
            new Update("lib-csv", "1.9.0", "1.10.0", 20, false),
            new Update("lib-log", "2.3.1", "2.3.2", 2, true),
            new Update("lib-date", "3.1.0", "3.1.1", 1, false),
            new Update("framework", "3.5.9", "4.0.1", 60, false),
            new Update("lib-pdf", "3.0.4", "3.0.5", 14, false));

    // #region sort
    static String where(Update u) {
        if (u.security()) return "すぐ: 1 つだけの PR";              // 脆弱性は、待たず、混ぜない
        if (u.daysOld() < 7) return "待つ: 出てから " + u.daysOld() + " 日";
        if (u.kind().equals("major")) return "計画: 移行の手順を調べる";
        return "まとめる: 週に 1 つの PR";
    }
    // #endregion sort

    public static void main(String[] args) {
        System.out.println("# まとめなければ、PR は " + UPDATES.size() + " 個");
        var groups = new ArrayList<String>();
        for (var u : UPDATES) {
            String w = where(u);
            System.out.printf("  %-10s %-7s → %-7s %-5s  %s%n", u.name(), u.from(), u.to(), u.kind(), w);
            if (!w.startsWith("待つ") && !w.startsWith("計画") && !(w.startsWith("まとめる") && groups.contains(w))) groups.add(w);
        }
        System.out.println("# 分けた後、今週見る PR は " + groups.size() + " 個");
    }
}
