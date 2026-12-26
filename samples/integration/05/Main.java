import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** 届いたファイルを、仕様書(spec.txt)の「異常のとき」のとおりに確かめる */
public class Main {
    record File(String name, String text) {}

    static final Map<String, Integer> sales = new LinkedHashMap<>();
    static final Map<String, String> taken = new HashMap<>();
    static int next = 1;

    // #region check
    /** 数えた件数と合計を、最後の行と比べる。合わなければ、1 件も取り込まない */
    static String check(File f, Map<String, Integer> rows) {
        String[] lines = f.text().split("\n");
        if (!lines[0].startsWith("H,")) return "H の行がない";
        String[] last = lines[lines.length - 1].split(",");
        if (!last[0].equals("T")) return "T の行がない(途中で切れた)";
        int count = 0, total = 0;
        for (String line : lines) {
            String[] c = line.split(",");
            if (!c[0].equals("D")) continue;
            count++;
            total += Integer.parseInt(c[3]);
            rows.put(c[1], Integer.parseInt(c[3]));
        }
        if (count != Integer.parseInt(last[1])) return "件数が違う: 数えた " + count + "、T は " + last[1];
        if (total != Integer.parseInt(last[2])) return "合計が違う: 数えた " + total + "、T は " + last[2];
        return null;
    }
    // #endregion check

    // #region receive
    static String receive(File f) {
        if (taken.containsKey(f.name())) return "取り込まない: 同じ名前が、もう済んでいる";
        int no = Integer.parseInt(f.name().replaceAll(".*_(\\d{3})\\.csv", "$1"));
        if (no > next) return "待つ: " + String.format("%03d", next) + " がまだ届いていない";
        var rows = new TreeMap<String, Integer>();
        String ng = check(f, rows);
        taken.put(f.name(), ng == null ? "済み" : "だめ");
        next = no + 1;
        if (ng != null) return "取り込まない: " + ng;
        sales.putAll(rows);                    // 売上番号が同じなら、後のもので上書き
        return rows.size() + " 件を取り込んだ";
    }
    // #endregion receive

    public static void main(String[] args) {
        var ok = new File("SALES_20261208_001.csv", "H,20261208,001\nD,S001,東京,1200\nD,S002,大阪,800\nT,2,2000\n");
        var cut = new File("SALES_20261208_002.csv", "H,20261208,002\nD,S003,東京,500\n");
        var lost = new File("SALES_20261208_003.csv", "H,20261208,003\nD,S003,東京,500\nT,2,1400\n");
        var redo = new File("SALES_20261208_004.csv", "H,20261208,004\nD,S002,大阪,900\nD,S003,東京,500\nD,S004,福岡,-300\nT,3,1100\n");
        for (File f : List.of(ok, ok, lost, cut, lost, redo)) {
            System.out.println(f.name() + "  " + receive(f));
        }
        System.out.println("取り込んだ売上 " + sales);
        System.out.println("合計 " + sales.values().stream().mapToInt(Integer::intValue).sum() + " 円");
    }
}
