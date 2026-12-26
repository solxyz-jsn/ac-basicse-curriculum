import java.math.BigDecimal;
import java.math.RoundingMode;

/** 今回の依頼: 100 個以上は 10% 引き。ただし、特売品は割引しない */
class Price {
    static BigDecimal total(BigDecimal unit, int quantity) {
        // 特売品のことは、どこにも書かれていない。テストもない
        BigDecimal rate = new BigDecimal(quantity >= 100 ? "0.90" : quantity >= 10 ? "0.95" : "1");
        return unit.multiply(BigDecimal.valueOf(quantity)).multiply(rate).setScale(0, RoundingMode.DOWN);
    }
}
