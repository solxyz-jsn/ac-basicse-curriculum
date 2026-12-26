import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        // 同じ値なら「等しい」と判定され、Set では 1 つにまとまる
        Set<CustomerKey> keys = new HashSet<>();
        keys.add(new CustomerKey("001", "C0001"));
        keys.add(new CustomerKey("001", "C0001"));
        System.out.println(keys.size());  // 1

        // Map のキーにも使える
        Map<ProductCode, Integer> stock = new HashMap<>();
        stock.put(new ProductCode("A001"), 10);
        System.out.println(stock.get(new ProductCode("A001")));  // 10

        // ラッパー型の ID は == ではなく equals で比べる
        Long idFromDb = 1000L;
        Long idFromRequest = Long.valueOf("1000");
        System.out.println(idFromDb == idFromRequest);       // false
        System.out.println(idFromDb.equals(idFromRequest));  // true
    }
}

/** record なら equals / hashCode / toString が全フィールドから自動で作られる */
record ProductCode(String value) {
    ProductCode {
        Objects.requireNonNull(value);
    }
}

/** 会社コード + 顧客コードの複合キー。record が使えない場合の書き方 */
final class CustomerKey {
    private final String companyCode;
    private final String customerCode;

    CustomerKey(String companyCode, String customerCode) {
        this.companyCode = Objects.requireNonNull(companyCode);
        this.customerCode = Objects.requireNonNull(customerCode);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CustomerKey other)) return false;  // null もここで false になる
        return companyCode.equals(other.companyCode)
                && customerCode.equals(other.customerCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(companyCode, customerCode);  // equals で比べるフィールドと同じものを使う
    }
}
