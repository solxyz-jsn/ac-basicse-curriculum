public class Main {
    // #region generated
    /**
     * 割引後の金額を計算します。
     * 1 円未満は切り捨てます。
     */
    static int discount(int price, int percent) {
        double rate = (100 - percent) / 100.0;
        return (int) (price * rate);
    }
    // #endregion generated

    // #region fixed
    static int discountFixed(int price, int percent) {
        return price * (100 - percent) / 100;
    }
    // #endregion fixed

    public static void main(String[] args) {
        System.out.println("== よく試す値(3 割引)");
        for (int price : new int[] {100, 1_000, 5_000, 10_000}) {
            System.out.println(price + " 円 → " + discount(price, 30) + " 円");
        }

        System.out.println("== 1 円から 10,000 円まで、全部を整数の計算と比べる");
        for (int percent : new int[] {10, 20, 30}) {
            int ng = 0;
            String first = "";
            for (int price = 1; price <= 10_000; price++) {
                int expected = discountFixed(price, percent);
                int actual = discount(price, percent);
                if (expected != actual) {
                    ng++;
                    if (first.isEmpty()) {
                        first = "、最初は " + price + " 円(正しくは " + expected + "、結果は " + actual + ")";
                    }
                }
            }
            System.out.println(percent + " % 引き: 違い " + ng + " 件" + first);
        }
        System.out.println("90 * 0.7 = " + 90 * 0.7);
    }
}
