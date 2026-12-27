package sales;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** 月ごとの税込売上を集計する */
public class SalesReport {
    static final BigDecimal TAX_RATE = new BigDecimal("1.10");

    record Sale(String code, BigDecimal price, int quantity, LocalDate orderedOn) {
        BigDecimal amount() { return price.multiply(BigDecimal.valueOf(quantity)); }
    }
    record BadLine(int number, String reason) {}
    record Result(Map<YearMonth, BigDecimal> totals, List<BadLine> badLines) {}

    /** 決まりに合わない行。呼び出し元が記録して、次の行へ進む */
    static class BadLineException extends Exception {
        BadLineException(String message, Throwable cause) { super(message, cause); }
    }

    /** 1 行目は見出しとして読み飛ばす */
    static Result aggregate(List<String> lines) {
        Map<YearMonth, BigDecimal> totals = new TreeMap<>();
        List<BadLine> bad = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            try {
                Sale sale = parse(lines.get(i));
                totals.merge(YearMonth.from(sale.orderedOn()), sale.amount(), BigDecimal::add);
            } catch (BadLineException e) {
                bad.add(new BadLine(i + 1, e.getMessage()));
            }
        }
        return new Result(totals, bad);
    }

    static Sale parse(String line) throws BadLineException {
        String[] cols = line.split(",", -1);
        if (cols.length != 4) throw new BadLineException("列が 4 つではない(" + cols.length + ")", null);
        BigDecimal price;
        int quantity;
        try {
            price = new BigDecimal(cols[1]);
        } catch (NumberFormatException e) {
            throw new BadLineException("単価が数ではない「" + cols[1] + "」", e);
        }
        if (price.signum() <= 0) throw new BadLineException("単価が 0 以下「" + cols[1] + "」", null);
        try {
            quantity = Integer.parseInt(cols[2]);
        } catch (NumberFormatException e) {
            throw new BadLineException("数量が整数ではない「" + cols[2] + "」", e);
        }
        if (quantity < 1) throw new BadLineException("数量が 1 未満「" + cols[2] + "」", null);
        try {
            return new Sale(cols[0], price, quantity, LocalDate.parse(cols[3]));
        } catch (DateTimeException e) {
            throw new BadLineException("受注日が正しくない「" + cols[3] + "」", e);
        }
    }

    /** 月の合計から、税込の金額を求める。1 円未満は切り捨てる */
    static BigDecimal withTax(BigDecimal total) {
        return total.multiply(TAX_RATE).setScale(0, RoundingMode.DOWN);
    }

    public static void main(String[] args) throws IOException {
        // Windows で作った CSV なので、Shift_JIS に「①」などを足した windows-31j で読む
        Result result = aggregate(Files.readAllLines(Path.of(args[0]), Charset.forName("windows-31j")));
        result.totals().forEach((month, total) ->
                System.out.printf("%s  税込 %,d 円%n", month, withTax(total).toBigIntegerExact()));
        System.out.println("集計しなかった行 " + result.badLines().size() + " 件");
        result.badLines().forEach(b -> System.out.println("  " + b.number() + " 行目: " + b.reason()));
    }
}
