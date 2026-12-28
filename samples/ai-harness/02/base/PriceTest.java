import java.math.BigDecimal;

class PriceTest {
    static int failed;

    public static void main(String[] args) {
        check("9 個は割引なし", 9, "2997");
        check("10 個から 5% 引き", 10, "3163");
        check("端数は切り捨て", 11, "3479");
        System.exit(failed == 0 ? 0 : 1);
    }

    static void check(String name, int quantity, String expected) {
        String actual = Price.total(new BigDecimal("333"), quantity).toPlainString();
        if (!actual.equals(expected)) {
            failed++;
            System.out.println(name + ": 期待 " + expected + "、実際 " + actual);
        }
    }
}
