/**
 * 要件   R-03    一定額以上の注文は、送料を無料にしたい
 * 基本設計 BD-03-2 商品合計(税抜)が 10,000 円以上なら送料 0 円、未満なら 800 円。画面の「送料」欄に出す
 * 詳細設計 DD-03-2 ShippingFee.of(商品合計)。商品合計が 0 以下なら IllegalArgumentException
 */
public class Main {

    static class ShippingFee {
        private static final int FREE_FROM = 10_000;
        private static final int FEE = 800;

        static int of(int itemsTotal) {
            if (itemsTotal <= 0) {
                throw new IllegalArgumentException("商品合計は 1 円以上です: " + itemsTotal);
            }
            return itemsTotal >= FREE_FROM ? 0 : FEE;
        }
    }

    public static void main(String[] args) {
        for (int total : new int[] {9_999, 10_000, 10_001}) {
            System.out.printf("商品合計 %,d 円 → 送料 %,d 円%n", total, ShippingFee.of(total));
        }
        try {
            ShippingFee.of(0);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}
