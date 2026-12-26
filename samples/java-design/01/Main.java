import java.util.ArrayList;
import java.util.List;

/** 1 つのクラスに全部を書いた形と、変わる理由ごとに分けた形 */
public class Main {
    record Order(String no, String customer, int amount) {}

    // #region before
    /** 計算、保存、通知を、全部自分でする。試すには、本物の DB とメールが要る */
    static class OrderServiceBefore {
        void accept(Order order) {
            int tax = order.amount() / 10;
            new RealDatabase().save(order.no(), order.amount() + tax);
            new RealMail().send(order.customer(), order.no() + " を受け付けました");
        }
    }
    // #endregion before

    static class RealDatabase {
        void save(String no, int total) { throw new IllegalStateException("本番の DB につながりません"); }
    }

    static class RealMail {
        void send(String to, String text) { throw new IllegalStateException("本番のメールサーバーにつながりません"); }
    }

    // #region after
    interface OrderStore { void save(String no, int total); }
    interface Notifier { void send(String to, String text); }

    /** 決まりだけを持つ。税率が変わったら、ここだけを直す */
    static class TaxRule {
        int withTax(int amount) { return amount + amount / 10; }
    }

    /** 順番だけを持つ。相手が DB か、メールかを知らない */
    static class OrderService {
        private final TaxRule tax;
        private final OrderStore store;
        private final Notifier notifier;

        OrderService(TaxRule tax, OrderStore store, Notifier notifier) {
            this.tax = tax;
            this.store = store;
            this.notifier = notifier;
        }

        void accept(Order order) {
            store.save(order.no(), tax.withTax(order.amount()));
            notifier.send(order.customer(), order.no() + " を受け付けました");
        }
    }
    // #endregion after

    // #region lsp
    /** 約束: 保存したものは、後で件数に入る */
    static class ListStore implements OrderStore {
        final List<String> rows = new ArrayList<>();
        public void save(String no, int total) { rows.add(no + " " + total + " 円"); }
    }

    /** 型は合っているが、約束を守っていない。呼ぶ側が困る */
    static class ReadOnlyStore implements OrderStore {
        public void save(String no, int total) { throw new UnsupportedOperationException("保存はできません"); }
    }
    // #endregion lsp

    public static void main(String[] args) {
        var order = new Order("A001", "青葉商事", 12_000);

        System.out.println("# 分ける前を、手元で試す");
        try {
            new OrderServiceBefore().accept(order);
        } catch (IllegalStateException e) {
            System.out.println("試せない: " + e.getMessage());
        }

        System.out.println("# 分けた後を、手元で試す");
        var store = new ListStore();
        var sent = new ArrayList<String>();
        new OrderService(new TaxRule(), store, (to, text) -> sent.add(to + " へ「" + text + "」")).accept(order);
        System.out.println("保存した: " + store.rows);
        System.out.println("送った: " + sent);

        System.out.println("# 約束を守らない部品を渡す");
        try {
            new OrderService(new TaxRule(), new ReadOnlyStore(), (to, text) -> { }).accept(order);
        } catch (UnsupportedOperationException e) {
            System.out.println("コンパイルは通ったのに、動かすと: " + e.getMessage());
        }
    }
}
