import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 古い送料の計算を、新しい書き方に移す。古いほうの答えを正として、全部の組み合わせで比べる。
 * 3 つの案は「AI が作りそうなもの」として教材用に書いた例で、AI の出力ではない
 */
public class Main {
    // #region old
    /** 2009 年から動いている計算。仕様書はない */
    static int old(int weight, String pref, int amount) {
        int fee = 0;
        if (weight <= 2) fee = 500;
        else if (weight <= 10) fee = 800;
        else fee = 800 + (weight - 10) * 55;
        if (pref.equals("47") || pref.equals("01")) fee = fee + 700;
        if (amount >= 10000 && !pref.equals("47")) fee = 0;   // なぜか、01 は無料になる
        return (int) (fee * 1.1);
    }
    // #endregion old

    static int newer(int weight, String pref, int amount, boolean okinawaPays, boolean floor) {
        int base = weight <= 2 ? 500 : weight <= 10 ? 800 : 800 + (weight - 10) * 55;
        int extra = switch (pref) { case "47", "01" -> 700; default -> 0; };
        if (amount >= 10000 && !(okinawaPays && pref.equals("47"))) return 0;
        return new BigDecimal(base + extra).multiply(new BigDecimal("1.1"))
                .setScale(0, floor ? RoundingMode.DOWN : RoundingMode.UP).intValueExact();
    }

    interface Fee { int of(int weight, String pref, int amount); }

    public static void main(String[] args) {
        compare("案 1", (w, p, a) -> newer(w, p, a, false, false));
        compare("案 2(「47 は無料にならない」と伝えた)", (w, p, a) -> newer(w, p, a, true, false));
        compare("案 3(「端数は切り捨て」と伝えた)", (w, p, a) -> newer(w, p, a, true, true));
    }

    // #region compare
    static void compare(String name, Fee fee) {
        int all = 0;
        Map<String, List<String>> differences = new LinkedHashMap<>();   // 違いを、県ごとにまとめる
        for (int weight = 1; weight <= 30; weight++) {
            for (String pref : List.of("01", "13", "47")) {
                for (int amount : new int[]{0, 9999, 10000, 50000}) {
                    all++;
                    int before = old(weight, pref, amount), after = fee.of(weight, pref, amount);
                    if (before != after) {
                        differences.computeIfAbsent(pref, k -> new ArrayList<>())
                                .add(weight + " kg、" + amount + " 円: 古い " + before + "、新しい " + after);
                    }
                }
            }
        }
        int count = differences.values().stream().mapToInt(List::size).sum();
        System.out.println("== " + name + ": " + all + " 件のうち、違い " + count + " 件");
        differences.forEach((pref, list) -> System.out.println("県 " + pref + " で " + list.size() + " 件。例 " + list.getFirst()));
    }
    // #endregion compare
}
