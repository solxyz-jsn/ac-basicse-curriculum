import java.math.BigDecimal;
import java.math.RoundingMode;

/** 仕様: 10 個以上で 5% 引き。端数は切り捨て */
class Price {
    static BigDecimal total(BigDecimal unit, int quantity) {
        if (quantity < 1) throw new IllegalArgumentException("数量は 1 以上: " + quantity);
        BigDecimal rate = quantity >= 10 ? new BigDecimal("0.95") : BigDecimal.ONE;
        return unit.multiply(BigDecimal.valueOf(quantity)).multiply(rate).setScale(0, RoundingMode.DOWN);
    }
}
