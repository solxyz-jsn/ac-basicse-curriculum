import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** 使える人日の中に、優先順に入れていく。その後、変更の依頼を受けたときに、何が押し出されるかを見る */
public class Main {
    static final int CAPACITY = 80;   // 使える人日
    static final List<String> ORDER = List.of("必須", "重要", "あれば");

    record Item(String id, String text, String kind, int days) {}

    public static void main(String[] args) throws Exception {
        List<Item> items = Files.readAllLines(Path.of("scope.csv")).stream().skip(1)
                .map(line -> line.split(",")).map(c -> new Item(c[0], c[1], c[3], Integer.parseInt(c[4]))).toList();
        System.out.println("== 合意したとき(使える人日 " + CAPACITY + ")");
        fit(items, 0);

        int accepted = 0;
        System.out.println("== 変更の依頼");
        for (String line : Files.readAllLines(Path.of("changes.csv")).stream().skip(1).toList()) {
            String[] c = line.split(",");
            if (c[4].equals("受ける")) accepted += Integer.parseInt(c[3]);
            System.out.println(c[1] + " " + c[2] + " +" + c[3] + " → " + c[4] + "(受けた合計 " + accepted + ")");
        }
        System.out.println("== 変更を受けた後");
        fit(items, accepted);
    }

    // #region fit
    static void fit(List<Item> items, int changes) {
        int left = CAPACITY - changes;
        List<String> out = new ArrayList<>();
        for (String kind : ORDER) {
            for (Item item : items) {
                if (!item.kind().equals(kind)) continue;
                if (item.days() <= left) {
                    left -= item.days();
                } else {
                    out.add(item.id() + " " + item.text() + "(" + kind + "、" + item.days() + " 人日)");
                }
            }
        }
        System.out.println("残り: " + left + " 人日。入らないもの: " + (out.isEmpty() ? "なし" : String.join("、", out)));
    }
    // #endregion fit
}
