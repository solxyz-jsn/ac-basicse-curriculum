/** 部品は 2 つとも単体テストに通るのに、つなぐと間違う例 */
public class Main {
    /** 明細の合計を返す。詳細設計: 税込の金額を返す */
    static class Cart {
        static int total(int unitPrice, int quantity) {
            return unitPrice * quantity * 110 / 100;
        }
    }

    /** 送料を返す。詳細設計: 税抜の合計を受け取り、10,000 円以上なら 0 円 */
    static class ShippingFee {
        static int of(int totalWithoutTax) {
            return totalWithoutTax >= 10_000 ? 0 : 800;
        }
    }

    static void check(String name, int expected, int actual) {
        System.out.println((expected == actual ? "OK " : "NG ") + name + " 期待 " + expected + " / 実際 " + actual);
    }

    public static void main(String[] args) {
        System.out.println("== 単体テスト");
        check("Cart: 1,000 円 × 3 個の税込", 3300, Cart.total(1000, 3));
        check("ShippingFee: 税抜 9,999 円", 800, ShippingFee.of(9999));
        check("ShippingFee: 税抜 10,000 円", 0, ShippingFee.of(10_000));
        System.out.println("== 結合テスト");
        check("950 円 × 10 個(税抜 9,500 円)の送料", 800, ShippingFee.of(Cart.total(950, 10)));
    }
}
