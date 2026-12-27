package sales;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** 月ごとの税込売上を集計する。README.txt の決まりに合わせて、続きを作る */
public class SalesReport {
    static final BigDecimal TAX_RATE = new BigDecimal("1.10");

    /** 月の合計から、税込の金額を求める。1 円未満は切り捨てる */
    static BigDecimal withTax(BigDecimal total) {
        return total.multiply(TAX_RATE).setScale(0, RoundingMode.DOWN);
    }

    public static void main(String[] args) {
        System.out.println("ここから作る: " + args[0]);
    }
}
