import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class Main {
    public static void main(String[] args) {
        List<OrderLine> lines = List.of(
                new OrderLine("B002", 1),
                new OrderLine("A001", 3),
                new OrderLine("B002", 4),
                new OrderLine("A010", 2));

        // 商品コードごとに数量を合計する。帳票はコード順に出すので TreeMap
        Map<String, Integer> totals = new TreeMap<>();
        for (OrderLine line : lines) {
            totals.merge(line.productCode(), line.quantity(), Integer::sum);
        }
        System.out.println(totals);                          // {A001=3, A010=2, B002=5}
        System.out.println(totals.getOrDefault("C999", 0));  // 0

        // 商品マスタにないコードを探す(突合)。contains を繰り返すので Set にする
        Set<String> master = new HashSet<>(List.of("A001", "B002"));
        List<String> unknown = new ArrayList<>();
        for (String code : totals.keySet()) {
            if (!master.contains(code)) {
                unknown.add(code);
            }
        }
        System.out.println(unknown);                         // [A010]

        // 型引数を持つ自作の型:一覧画面の 1 ページ分
        Page<OrderLine> page = new Page<>(lines.subList(0, 2), lines.size());
        OrderLine first = page.items().get(0);               // キャスト不要
        System.out.println(first + " / 全 " + page.totalCount() + " 件");
        // OrderLine[productCode=B002, quantity=1] / 全 4 件
    }
}

record OrderLine(String productCode, int quantity) {}

/** どの型の一覧にも使えるページ。T は使う側が決める */
record Page<T>(List<T> items, long totalCount) {}
