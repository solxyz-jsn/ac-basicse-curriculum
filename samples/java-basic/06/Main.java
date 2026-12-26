import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

public class Main {
    public static void main(String[] args) {
        // double は 10 進数の小数を正確に表せない
        System.out.println(0.1 + 0.2);                              // 0.30000000000000004
        System.out.println((long) Math.floor(4.35 * 100));          // 434(435 のはず)

        // 同じ計算を BigDecimal で。文字列から作る
        BigDecimal unitPrice = new BigDecimal("4.35");
        System.out.println(unitPrice.multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.DOWN));                   // 435

        // 金額は値オブジェクトにし、税率と丸め方式を 1 か所にまとめる
        Price price = new Price(new BigDecimal("1999"));
        System.out.println(price.tax() + " / " + price.withTax());  // 199 / 2198

        // 比較は compareTo。equals はスケール(小数点以下の桁数)も比べる
        BigDecimal fromDb = new BigDecimal("1.00");
        BigDecimal fromScreen = new BigDecimal("1.0");
        System.out.println(fromDb.equals(fromScreen));              // false
        System.out.println(fromDb.compareTo(fromScreen) == 0);      // true

        // 割り算は桁数と丸め方式を必ず指定する
        System.out.println(new BigDecimal("10")
                .divide(new BigDecimal("3"), 2, RoundingMode.HALF_UP));  // 3.33

        // 端数処理の単位で結果が変わる:105 円 × 3 点の消費税
        List<Price> lines = List.of(new Price(new BigDecimal("105")),
                new Price(new BigDecimal("105")), new Price(new BigDecimal("105")));
        BigDecimal perLine = lines.stream().map(Price::tax).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal perInvoice = new Price(lines.stream().map(Price::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)).tax();
        System.out.println(perLine + " / " + perInvoice);           // 30 / 31
    }
}

/** 税抜金額。不変にし、税の計算はここだけで行う */
record Price(BigDecimal amount) {
    private static final BigDecimal TAX_RATE = new BigDecimal("0.10");

    Price {
        Objects.requireNonNull(amount);
        if (amount.signum() < 0) throw new IllegalArgumentException("金額が負: " + amount);
    }

    /** 消費税額(円未満切り捨て) */
    BigDecimal tax() {
        return amount.multiply(TAX_RATE).setScale(0, RoundingMode.DOWN);
    }

    BigDecimal withTax() {
        return amount.add(tax());
    }
}
