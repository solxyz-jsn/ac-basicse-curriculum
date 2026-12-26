import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** レビューの課題。わざと問題を残してある */
public class Main {
    record Order(String customer, String product, int quantity) {}

    static final List<Order> ORDERS = new ArrayList<>();
    static final List<String> ERRORS = new ArrayList<>();

    static int importOrders(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file);
        int count = 0;
        for (int i = 0; i < lines.size(); i++) {
            if (i == 0) {
                continue;
            }
            String[] c = lines.get(i).split(",");
            try {
                int q = Integer.parseInt(c[2]);
                if (q > 0 && q < 999) {
                    ORDERS.add(new Order(c[0], c[1], q));
                    count++;
                } else {
                    ERRORS.add(i + " 行目: 数量が正しくありません");
                }
            } catch (Exception e) {
                // 読めない行は飛ばす
            }
        }
        return count;
    }

    public static void main(String[] args) throws IOException {
        Path file = Path.of(args.length > 0 ? args[0] : "orders.csv");
        int times = args.length > 1 ? Integer.parseInt(args[1]) : 1;
        for (int i = 0; i < times; i++) {
            System.out.println("登録 " + importOrders(file) + " 件 / エラー " + ERRORS);
        }
        System.out.println("登録された受注 " + ORDERS.size() + " 件");
    }
}
