import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** design.txt の DD-01 を、番号のとおりに実装したもの */
public class Main {
    record Line(String product, int quantity) {}

    static class OrderException extends RuntimeException {
        OrderException(String code, String message) {
            super(code + " " + message);
        }
    }

    static final List<String> CUSTOMERS = List.of("C001", "C002");
    static final Map<String, Integer> STOCK = new LinkedHashMap<>(Map.of("P001", 10));
    static int nextNumber = 1;

    // #region register
    static String register(String customer, List<Line> lines) {
        // 1. 入力を確かめる
        if (lines.isEmpty()) {
            throw new OrderException("E001", "明細を 1 件以上入力してください");
        }
        for (Line line : lines) {
            if (line.quantity() < 1 || line.quantity() > 999) {
                throw new OrderException("E002", "数量は 1〜999 で入力してください");
            }
        }
        // 2. 得意先を取り出す
        if (!CUSTOMERS.contains(customer)) {
            throw new OrderException("E003", "得意先が見つかりません");
        }
        // 3. 明細を 1 件ずつ引き当てる
        Map<String, Integer> before = Map.copyOf(STOCK);
        for (Line line : lines) {
            int rest = STOCK.getOrDefault(line.product(), 0) - line.quantity();
            if (rest < 0) {
                STOCK.putAll(before);  // 3.2 それまでに引き当てた分を戻す
                throw new OrderException("E004", "在庫が足りません");
            }
            STOCK.put(line.product(), rest);
        }
        // 4. 5. 保存して、番号を返す
        return "A%03d".formatted(nextNumber++);
    }
    // #endregion register

    static void run(String title, String customer, List<Line> lines) {
        String result;
        try {
            result = "受注番号 " + register(customer, lines);
        } catch (OrderException e) {
            result = e.getMessage();
        }
        System.out.println(title + " → " + result + " / 在庫 " + STOCK.get("P001"));
    }

    public static void main(String[] args) {
        run("ふつうの受注", "C001", List.of(new Line("P001", 3)));
        run("明細なし", "C001", List.of());
        run("数量 0", "C001", List.of(new Line("P001", 0)));
        run("知らない得意先", "C999", List.of(new Line("P001", 1)));
        run("1 件目は足り、2 件目で不足", "C001", List.of(new Line("P001", 5), new Line("P001", 5)));
        run("知らない得意先で、数量も 0", "C999", List.of(new Line("P001", 0)));
    }
}
