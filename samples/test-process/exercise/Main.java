import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** テストケース(cases.csv)を、不具合入りの実装に当てて採点する。使い方: java Main.java [ファイル] */
public class Main {
    interface Fee {
        int of(int total, boolean remote, boolean gold);
    }

    record Case(int total, boolean remote, boolean gold, String expected) {
        @Override
        public String toString() {
            return total + " 円、離島 " + (remote ? "はい" : "いいえ") + "、" + (gold ? "ゴールド" : "通常");
        }
    }

    static int reject(int total) {
        if (total <= 0) {
            throw new IllegalArgumentException();
        }
        return total;
    }

    static final Fee CORRECT = (t, r, g) -> (reject(t) >= (g ? 5000 : 10000) ? 0 : 800) + (r ? 1200 : 0);

    /** ここから下を読む前に、自分のケースを作ること */
    static final Map<String, Fee> BUGS = new LinkedHashMap<>();
    static {
        BUGS.put("不具合 1", (t, r, g) -> (reject(t) > (g ? 5000 : 10000) || g && t == 5000 ? 0 : 800) + (r ? 1200 : 0));
        BUGS.put("不具合 2", (t, r, g) -> (reject(t) >= 10000 ? 0 : 800) + (r ? 1200 : 0));
        BUGS.put("不具合 3", (t, r, g) -> (reject(t) >= 5000 ? 0 : 800) + (r ? 1200 : 0));
        BUGS.put("不具合 4", (t, r, g) -> t >= 1 && t >= (g ? 5000 : 10000) ? 0 : CORRECT.of(t, r, g));
        BUGS.put("不具合 5", (t, r, g) -> r ? (reject(t) >= (g ? 5000 : 10000) ? 0 : 0) + 1200 : CORRECT.of(t, r, g));
        BUGS.put("不具合 6", (t, r, g) -> (t >= (g ? 5000 : 10000) ? 0 : 800) + (r ? 1200 : 0));
        BUGS.put("不具合 7", (t, r, g) -> g ? 0 + (reject(t) > 0 && r ? 1200 : 0) : CORRECT.of(t, r, g));
        BUGS.put("不具合 8", (t, r, g) -> (reject(t - 1) >= (g ? 4999 : 9999) ? 0 : 800) + (r ? 1200 : 0));
    }

    static String run(Fee fee, Case c) {
        try {
            return String.valueOf(fee.of(c.total(), c.remote(), c.gold()));
        } catch (IllegalArgumentException e) {
            return "エラー";
        }
    }

    public static void main(String[] args) throws IOException {
        List<Case> cases = new ArrayList<>();
        for (String line : Files.readAllLines(Path.of(args.length > 0 ? args[0] : "cases.csv")).stream().skip(1).toList()) {
            String[] c = line.split(",");
            cases.add(new Case(Integer.parseInt(c[0].strip()), c[1].strip().equals("はい"), c[2].strip().equals("ゴールド"), c[3].strip()));
        }
        boolean wrong = false;
        for (Case c : cases) {
            if (!run(CORRECT, c).equals(c.expected())) {
                System.out.println("期待値の間違い: " + c + " は " + c.expected() + " ではない。仕様を読み直す");
                wrong = true;
            }
        }
        if (wrong) {
            System.exit(1);
        }
        int found = 0;
        for (var bug : BUGS.entrySet()) {
            Case by = cases.stream().filter(c -> !run(bug.getValue(), c).equals(c.expected())).findFirst().orElse(null);
            if (by != null) {
                found++;
            }
            System.out.println(bug.getKey() + ": " + (by == null ? "見逃した" : "見つけた(" + by + ")"));
        }
        System.out.println("ケース " + cases.size() + " 件で、" + BUGS.size() + " 個のうち " + found + " 個を見つけた");
    }
}
