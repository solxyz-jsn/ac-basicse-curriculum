import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Main {
    public static void main(String[] args) {
        // 倉庫だけが違う 2 つの在庫キー
        System.out.println("class : " + new StockKeyClass("P01", "東京").equals(new StockKeyClass("P01", "大阪")));
        System.out.println("record: " + new StockKey("P01", "東京").equals(new StockKey("P01", "大阪")));
        System.out.println(new StockKeyClass("P01", "東京").toString().startsWith("StockKeyClass@"));
        System.out.println(new StockKey("P01", "東京"));

        // record に渡したリストを、あとから外で変える
        var ids = new ArrayList<>(List.of("P01", "P02"));  // 右辺を見れば型が分かる
        var shared = new SharedCart(ids);
        var safe = new Cart(ids);
        ids.add("P99");
        System.out.println("受け取ったまま : " + shared);
        System.out.println("List.copyOf    : " + safe);

        try {
            new Cart(List.of());
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        System.out.println(describe(new BankTransfer("みどり銀行")));
        System.out.println(describe(new CreditCard("1234")));
    }

    static String describe(Payment payment) {
        return switch (payment) {
            case BankTransfer b -> "振込(" + b.bank() + ")";
            case CreditCard c -> "カード(末尾 " + c.last4() + ")";
        };
    }
}

/** Java 8 の書き方。あとから warehouse を足したとき、equals と hashCode の直しを忘れた */
final class StockKeyClass {
    private final String productId;
    private final String warehouse;

    StockKeyClass(String productId, String warehouse) {
        this.productId = productId;
        this.warehouse = warehouse;
    }

    String getProductId() { return productId; }
    String getWarehouse() { return warehouse; }

    @Override
    public boolean equals(Object o) {
        return o instanceof StockKeyClass && productId.equals(((StockKeyClass) o).productId);
    }

    @Override
    public int hashCode() { return Objects.hash(productId); }
}

/** 同じものを record で書く。equals / hashCode / toString は項目から自動で作られる */
record StockKey(String productId, String warehouse) {}

/** 受け取ったリストを、そのまま持つ */
record SharedCart(List<String> productIds) {}

/** 検査とコピーを、コンストラクタで行う */
record Cart(List<String> productIds) {
    Cart {
        if (productIds.isEmpty()) {
            throw new IllegalArgumentException("商品がありません");
        }
        productIds = List.copyOf(productIds);
    }
}

/** 支払方法は、この 2 種類だけ */
sealed interface Payment permits BankTransfer, CreditCard {}

record BankTransfer(String bank) implements Payment {}

record CreditCard(String last4) implements Payment {}
