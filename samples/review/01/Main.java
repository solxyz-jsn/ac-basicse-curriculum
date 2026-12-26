import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** レビューの練習用。わざと問題を残してある */
public class Main {
    record Line(String product, int quantity) {}

    static class Order {
        String customer;
        String tel;
        String status;
        String owner;
        List<Line> lines;

        Order(String customer, String tel, String status, String owner, List<Line> lines) {
            this.customer = customer;
            this.tel = tel;
            this.status = status;
            this.owner = owner;
            this.lines = lines;
        }
    }

    static final Map<String, Order> ORDERS = new HashMap<>();
    static final Map<String, Integer> STOCK = new HashMap<>(Map.of("P001", 10));

    // #region cancel
    static String cancel(String orderNo, String user) {
        Order order = ORDERS.get(orderNo);
        if (order.status == "出荷済") {
            return "E005";
        }
        order.status = "取消";
        for (Line l : order.lines) {
            STOCK.put(l.product(), STOCK.get(l.product()) + l.quantity());
        }
        System.out.println("  [ログ] 取消 " + orderNo + " " + order.customer + " " + order.tel);
        return "OK";
    }
    // #endregion cancel

    /** DB から読んだ値は、毎回新しい String になる */
    static String fromDb(String value) {
        return new String(value);
    }

    static void run(String title, String orderNo, String user) {
        String result;
        try {
            result = cancel(orderNo, user);
        } catch (RuntimeException e) {
            result = e.getClass().getSimpleName();
        }
        System.out.println(title + " → " + result + " / 在庫 " + STOCK.get("P001"));
    }

    public static void main(String[] args) {
        List<Line> lines = List.of(new Line("P001", 3));
        ORDERS.put("A001", new Order("青葉商事", "03-0000-0001", fromDb("受付"), "sato", lines));
        ORDERS.put("A002", new Order("若松工業", "03-0000-0002", fromDb("出荷済"), "sato", lines));

        run("受付の受注を取り消す", "A001", "sato");
        if (args.length > 0) {
            run("同じ受注をもう一度取り消す", "A001", "sato");
            run("出荷済の受注を取り消す", "A002", "sato");
            run("ない受注を取り消す", "A999", "sato");
            run("無関係の人が取り消す", "A002", "tanaka");
        }
    }
}
