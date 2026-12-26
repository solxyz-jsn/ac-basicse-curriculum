import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** テスト仕様書(cases.csv)を読み、そのとおりに実行して、結果を並べる */
public class Main {
    static int shippingFee(int itemsTotal) {
        if (itemsTotal < 0) {
            throw new IllegalArgumentException("商品合計は 1 円以上です");
        }
        return itemsTotal >= 10_000 ? 0 : 800;
    }

    public static void main(String[] args) throws IOException {
        List<String> lines = Files.readAllLines(Path.of("cases.csv"));
        int ng = 0;
        for (String line : lines.stream().skip(1).toList()) {
            String[] c = line.split(",");
            String actual;
            try {
                actual = String.valueOf(shippingFee(Integer.parseInt(c[2])));
            } catch (IllegalArgumentException e) {
                actual = "エラー";
            }
            boolean ok = actual.equals(c[3]);
            if (!ok) {
                ng++;
            }
            System.out.println((ok ? "OK " : "NG ") + c[0] + " " + c[1] + " → " + actual + (ok ? "" : "(期待 " + c[3] + ")"));
        }
        System.out.println("全 " + (lines.size() - 1) + " 件、NG " + ng + " 件");
    }
}
