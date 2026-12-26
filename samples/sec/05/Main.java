import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 診断の指摘を、点数と、このシステムでの事情から並べる */
public class Main {
    // #region cvss
    /** CVSS v3.1 の基本値。公開されている計算の決まりのとおり */
    static double base(String vector) {
        Map<String, String> m = new HashMap<>();
        for (String p : vector.split("/")) m.put(p.split(":")[0], p.split(":")[1]);
        boolean changed = m.get("S").equals("C");
        double av = Map.of("N", 0.85, "A", 0.62, "L", 0.55, "P", 0.2).get(m.get("AV"));
        double ac = Map.of("L", 0.77, "H", 0.44).get(m.get("AC"));
        double pr = Map.of("N", 0.85, "L", changed ? 0.68 : 0.62, "H", changed ? 0.5 : 0.27).get(m.get("PR"));
        double ui = Map.of("N", 0.85, "R", 0.62).get(m.get("UI"));
        Map<String, Double> cia = Map.of("H", 0.56, "L", 0.22, "N", 0.0);
        double iss = 1 - (1 - cia.get(m.get("C"))) * (1 - cia.get(m.get("I"))) * (1 - cia.get(m.get("A")));
        double impact = changed ? 7.52 * (iss - 0.029) - 3.25 * Math.pow(iss - 0.02, 15) : 6.42 * iss;
        if (impact <= 0) return 0;
        double total = impact + 8.22 * av * ac * pr * ui;
        return roundUp(Math.min(changed ? 1.08 * total : total, 10));
    }

    static double roundUp(double x) {
        long n = Math.round(x * 100_000);
        return n % 10_000 == 0 ? n / 100_000.0 : (n / 10_000 + 1) / 10.0;
    }
    // #endregion cvss

    record Finding(String no, String name, double score, boolean reachable, boolean personal, boolean reproduced) {}

    // #region plan
    static String plan(Finding f) {
        if (!f.reproduced()) return "先に、自分たちで確かめる";
        if (f.score() == 0) return "受け入れるかを決めて、理由を残す";
        if (f.reachable() && f.personal()) return "公開の前に直す。公開済みなら、止めることも考える";
        return "期限を決めて直す";
    }
    // #endregion plan

    public static void main(String[] args) throws Exception {
        System.out.println("# 計算の確かめ");
        System.out.println(base("AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:H/A:H") + "  (Log4Shell の公開値は 10.0)");

        List<Finding> all = Files.readAllLines(Path.of("findings.csv")).stream().skip(1)
                .map(l -> l.split(",", -1))
                .map(c -> new Finding(c[0], c[1], base(c[3]), c[4].equals("はい"), c[5].equals("個人情報"), c[6].equals("した")))
                .toList();

        System.out.println("# 点数だけで並べる");
        all.stream().sorted(Comparator.comparingDouble(Finding::score).reversed())
                .forEach(f -> System.out.println(f.no() + "  " + f.score() + "  " + f.name()));

        System.out.println("# することを決める");
        all.forEach(f -> System.out.println(f.no() + "  " + f.score() + "  " + plan(f)));
    }
}
