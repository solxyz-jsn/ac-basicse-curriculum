import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Main {
    static final List<Order> ORDERS = List.of(
            new Order("A001", "青葉商事", 12_000, false),
            new Order("A002", "若松工業", 80_000, false),
            new Order("A003", "青葉商事", 50_000, true),   // 取消
            new Order("A004", "青葉商事", 30_000, false),
            new Order("A005", "若松工業", 5_000, false));

    public static void main(String[] args) {
        // 同じ処理を 2 通りで書き、結果が同じことを確かめる
        System.out.println("得意先ごとの売上");
        System.out.println("  Java 8 以前: " + totalsWithLoop(ORDERS));
        System.out.println("  Stream     : " + totalsWithStream(ORDERS));

        System.out.println("1 万円以上の受注番号(金額の大きい順)");
        System.out.println("  Java 8 以前: " + largeOrdersWithLoop(ORDERS));
        System.out.println("  Stream     : " + largeOrdersWithStream(ORDERS));

        System.out.println("最初の有効な 3 万円以上の受注を探す");
        String found = ORDERS.stream()
                .peek(o -> System.out.println("  見た: " + o.id()))
                .filter(o -> !o.canceled())
                .filter(o -> o.amount() >= 30_000)
                .map(Order::id)
                .findFirst()
                .orElse("なし");
        System.out.println("  見つけた: " + found);
    }

    /** for 文。入れ物を作り、自分で詰めていく */
    static Map<String, Integer> totalsWithLoop(List<Order> orders) {
        Map<String, Integer> totals = new TreeMap<>();
        for (Order o : orders) {
            if (o.canceled()) {
                continue;
            }
            Integer current = totals.get(o.customer());
            totals.put(o.customer(), current == null ? o.amount() : current + o.amount());
        }
        return totals;
    }

    /** Stream。「取消を除き、得意先で分け、金額を合計する」と読める */
    static Map<String, Integer> totalsWithStream(List<Order> orders) {
        return orders.stream()
                .filter(o -> !o.canceled())
                .collect(Collectors.groupingBy(
                        Order::customer, TreeMap::new, Collectors.summingInt(Order::amount)));
    }

    static List<String> largeOrdersWithLoop(List<Order> orders) {
        List<Order> work = new ArrayList<>();
        for (Order o : orders) {
            if (!o.canceled() && o.amount() >= 10_000) {
                work.add(o);
            }
        }
        Collections.sort(work, new Comparator<Order>() {
            @Override
            public int compare(Order a, Order b) {
                return Integer.compare(b.amount(), a.amount());
            }
        });
        List<String> ids = new ArrayList<>();
        for (Order o : work) {
            ids.add(o.id());
        }
        return ids;
    }

    static List<String> largeOrdersWithStream(List<Order> orders) {
        return orders.stream()
                .filter(o -> !o.canceled() && o.amount() >= 10_000)
                .sorted(Comparator.comparingInt(Order::amount).reversed())
                .map(Order::id)
                .toList();
    }
}

record Order(String id, String customer, int amount, boolean canceled) {}
