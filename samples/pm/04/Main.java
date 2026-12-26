import java.util.List;

/** 機能ごとのテスト密度とバグ密度を目安と比べ、次に見る場所を決める。目安の数字は、教材用に作ったもの */
public class Main {
    // #region zone
    record Module(String name, double kiloLines, int tests, int bugs) {
        double testDensity() { return tests / kiloLines; }
        double bugDensity() { return bugs / kiloLines; }
    }

    static String level(double value, double low, double high) {
        return value < low ? "少ない" : value > high ? "多い" : "範囲内";
    }

    /** 数字は、良い悪いを決めない。どこを見に行くかを決める */
    static String next(String tests, String bugs) {
        return switch (tests + "/" + bugs) {
            case "範囲内/範囲内" -> "中身の偏りを見る";
            case "少ない/少ない" -> "見つけていないだけかもしれない。抜けている観点を探す";
            case "範囲内/少ない" -> "作りがよいのか、テストが甘いのか。テストの中身を読む";
            case "範囲内/多い", "多い/多い" -> "作りに問題がある。設計から見直すかを決める";
            case "少ない/多い" -> "まだ出る。テストを続ける前に、作りを見直す";
            default -> "なぜ多くなったのかを聞く。同じことを何度も試していないか";
        };
    }
    // #endregion zone

    public static void main(String[] args) {
        List<Module> modules = List.of(new Module("受注", 10, 1000, 30), new Module("在庫", 4, 200, 4),
                new Module("請求", 5, 550, 45), new Module("マスタ", 8, 880, 4), new Module("帳票", 3, 480, 9));
        System.out.println("目安: テスト密度 80 〜 120 件 / KL、バグ密度 2 〜 4 件 / KL");
        for (Module m : modules) {
            String tests = level(m.testDensity(), 80, 120), bugs = level(m.bugDensity(), 2, 4);
            System.out.printf("%s: テスト %.0f(%s)、バグ %.1f(%s)→ %s%n", m.name(), m.testDensity(), tests, m.bugDensity(), bugs, next(tests, bugs));
        }

        System.out.println("== 範囲内だった「受注」の、バグ 30 件の中身");
        record Cause(String name, int count) {}
        for (Cause c : List.of(new Cause("変更の画面: 締め日の境目", 19), new Cause("一覧: 並び順", 4),
                new Cause("登録: 入力の確認", 4), new Cause("そのほか", 3))) {
            System.out.println(c.name() + " " + c.count() + " 件(" + Math.round(c.count() * 100 / 30.0) + "%)");
        }
    }
}
