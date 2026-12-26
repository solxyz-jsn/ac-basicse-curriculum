import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** 同じ出来事でも、知らせ方の決まりで、通知の数がどう変わるかを数える */
public class Main {
    // CPU 使用率(1 分ごと)。80% のあたりを行き来してから、本当に高くなる。途中で 1 分だけ下がる
    static final int[] CPU = {60, 79, 82, 78, 83, 77, 81, 76, 60, 58, 85, 91, 94, 96, 79, 88, 86, 84, 72, 65};

    // #region cpu
    record Rule(String name, int on, int off, int minutes) {
        /** on 以上が minutes 回続いたら鳴り、off 未満になったら止む */
        List<String> run(int[] values) {
            List<String> notices = new ArrayList<>();
            boolean firing = false;
            int over = 0;
            for (int minute = 0; minute < values.length; minute++) {
                over = values[minute] >= on ? over + 1 : 0;
                if (!firing && over >= minutes) {
                    firing = true;
                    notices.add(minute + "分 発生");
                } else if (firing && values[minute] < off) {
                    firing = false;
                    notices.add(minute + "分 復旧");
                }
            }
            return notices;
        }
    }
    // #endregion cpu

    record Alert(String target, String message, String cause, boolean needsHuman) {}

    public static void main(String[] args) {
        System.out.println("== CPU の知らせ方");
        for (Rule rule : List.of(new Rule("80% を超えたら", 80, 80, 1),
                new Rule("80% が 3 分続いたら", 80, 80, 3),
                new Rule("80% が 3 分続いたら。70% を切るまで復旧としない", 80, 70, 3))) {
            List<String> notices = rule.run(CPU);
            System.out.println(rule.name() + ": " + notices.size() + " 通 " + notices);
        }

        System.out.println("== DB サーバーが止まった夜");
        List<Alert> alerts = alerts();
        System.out.println("そのまま送る: " + alerts.size() + " 通");
        Map<String, Integer> byCause = new TreeMap<>();
        for (Alert alert : alerts) byCause.merge(alert.cause(), 1, Integer::sum);
        System.out.println("原因の側の監視にまとめる: " + byCause.size() + " 通 " + byCause);
        List<String> human = alerts.stream().filter(Alert::needsHuman).map(Alert::cause).distinct().toList();
        System.out.println("今すぐ人が動くものだけ電話する: " + human.size() + " 通 " + human);
    }

    /** cause は、依存関係をたどった先。AP サーバーの監視は、DB の監視に依存している */
    static List<Alert> alerts() {
        List<Alert> alerts = new ArrayList<>();
        alerts.add(new Alert("db1", "DB に接続できない", "db1 停止", true));
        for (int ap = 1; ap <= 4; ap++) {
            for (String message : List.of("ヘルスチェックの失敗", "応答時間の超過", "エラー率の超過", "ログに ERROR", "接続プールの枯渇")) {
                alerts.add(new Alert("ap" + ap, message, "db1 停止", true));
            }
        }
        for (String job : List.of("売上集計", "請求作成", "在庫連携")) {
            alerts.add(new Alert("batch1", job + " 異常終了", "db1 停止", true));
        }
        alerts.add(new Alert("ap3", "ディスク使用率 81%", "ap3 ディスク", false));  // 朝の対応でよい
        return alerts;
    }
}
