import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/** 旧と新の請求の結果を 1 件ずつ比べ、差を「説明の付くもの」と「調べるもの」に分ける */
public class Main {
    record Bill(String customer, int net, int tax, int total) {}

    public static void main(String[] args) throws Exception {
        Map<String, Bill> old = read("old.csv");
        Map<String, Bill> now = read("new.csv");
        // #region compare
        int same = 0, known = 0, unknown = 0;
        TreeSet<String> numbers = new TreeSet<>(old.keySet());
        numbers.addAll(now.keySet());   // 片方にしかないものも、必ず見る
        for (String no : numbers) {
            Bill a = old.get(no), b = now.get(no);
            if (a != null && a.equals(b)) {
                same++;
            } else if (a != null && b != null && a.net() == b.net() && Math.abs(a.tax() - b.tax()) == 1) {
                known++;
                System.out.println("K-01 " + no + " 消費税 " + a.tax() + " → " + b.tax());
            } else {
                unknown++;
                System.out.println("調べる " + no + " " + (a == null ? "新にだけある" : b == null ? "新にない(旧 " + a.total() + " 円)"
                        : "税抜き " + a.net() + " → " + b.net()));
            }
        }
        // #endregion compare
        System.out.println("一致 " + same + "、説明の付く差 " + known + "、調べる差 " + unknown);
        System.out.println("件数: 旧 " + old.size() + "、新 " + now.size());
        System.out.println("合計: 旧 " + old.values().stream().mapToInt(Bill::total).sum()
                + "、新 " + now.values().stream().mapToInt(Bill::total).sum());
    }

    static Map<String, Bill> read(String file) throws Exception {
        Map<String, Bill> bills = new TreeMap<>();
        for (String line : Files.readAllLines(Path.of(file)).stream().skip(1).toList()) {
            String[] c = line.split(",");
            bills.put(c[0], new Bill(c[1], Integer.parseInt(c[2]), Integer.parseInt(c[3]), Integer.parseInt(c[4])));
        }
        return bills;
    }
}
