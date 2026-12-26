import java.util.ArrayList;
import java.util.List;

public class Main {
    // #region classes
    /** 受注。明細は受注の一部で、受注なしでは存在しない */
    static class Order {
        private final String customer;
        private final List<OrderLine> lines = new ArrayList<>();

        Order(String customer) {
            this.customer = customer;
        }

        void add(String product, int quantity) {
            lines.add(new OrderLine(product, quantity));
        }

        List<OrderLine> lines() {
            return List.copyOf(lines);
        }

        String customer() {
            return customer;
        }
    }

    record OrderLine(String product, int quantity) {}

    /** 保存する相手。本番は DB、テストはメモリー */
    interface OrderRepository {
        String save(Order order);
    }

    static class JdbcOrderRepository implements OrderRepository {
        @Override
        public String save(Order order) {
            log("OrderService", "JdbcOrderRepository", "save(order)");
            return "A001";
        }
    }

    static class StockService {
        boolean reserve(String product, int quantity) {
            log("OrderService", "StockService", "reserve(" + product + ", " + quantity + ")");
            return quantity <= 10;
        }
    }

    static class OrderService {
        private final StockService stock;
        private final OrderRepository repository;

        OrderService(StockService stock, OrderRepository repository) {
            this.stock = stock;
            this.repository = repository;
        }

        String register(Order order) {
            for (OrderLine line : order.lines()) {
                if (!stock.reserve(line.product(), line.quantity())) {
                    return "E004";
                }
            }
            return repository.save(order);
        }
    }
    // #endregion classes

    /** だれが、だれの、何を呼んだかを出す。シーケンス図の矢印 1 本が 1 行になる */
    static void log(String from, String to, String message) {
        System.out.println("  " + from + " → " + to + ": " + message);
    }

    static void run(String title, int quantity) {
        System.out.println(title);
        Order order = new Order("青葉商事");
        order.add("P001", 3);
        order.add("P002", quantity);
        OrderService service = new OrderService(new StockService(), new JdbcOrderRepository());
        log("画面", "OrderService", "register(order)");
        System.out.println("  画面 ← " + service.register(order));
    }

    public static void main(String[] args) {
        run("在庫が足りるとき", 5);
        run("2 件目の在庫が足りないとき", 50);
    }
}
