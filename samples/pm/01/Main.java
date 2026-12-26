import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 作業の一覧を点検し、いつ終わるか、どの作業が遅れると全体が遅れるかを計算する */
public class Main {
    // #region tasks
    record Task(String id, String name, int days, String deliverable, String owner, List<String> after) {}

    static final List<Task> PLAN = List.of(
            new Task("A", "要件の確認", 5, "要件一覧(合意済み)", "佐藤", List.of()),
            new Task("B", "画面の設計", 8, "画面設計書(承認済み)", "鈴木", List.of("A")),
            new Task("C", "DB の設計", 5, "テーブル定義書(承認済み)", "高橋", List.of("A")),
            new Task("D", "画面の製造", 10, "コードと単体テストの結果", "鈴木", List.of("B", "C")),
            new Task("E", "帳票の製造", 6, "コードと単体テストの結果", "高橋", List.of("C")),
            new Task("F", "結合テスト", 8, "テスト結果と不具合の一覧", "佐藤", List.of("D", "E")),
            new Task("G", "移行の準備", 12, "移行の手順書と予行の結果", "高橋", List.of("C")),
            new Task("H", "受け入れ", 5, "検収書", "佐藤", List.of("F", "G")));
    // #endregion tasks

    public static void main(String[] args) {
        System.out.println("== 点検");
        check(PLAN);
        check(List.of(new Task("X", "製造", 40, "", "", List.of())));

        System.out.println("== 日程(余裕が 0 日の作業が、全体の長さを決める)");
        Map<String, Integer> finish = finish(PLAN, "", 0);
        int end = end(finish);
        for (Task t : PLAN) {
            int slack = slack(t, end);
            System.out.printf("%s %s: %d 日目から %d 日目まで。余裕 %d 日%n", t.id(), t.name(), finish.get(t.id()) - t.days() + 1, finish.get(t.id()), slack);
        }
        System.out.println("全体 " + end + " 日");

        System.out.println("== 5 日遅れたら");
        for (Task t : PLAN) {
            System.out.println(t.name() + ": 全体は " + end(finish(PLAN, t.id(), 5)) + " 日");
        }
    }

    // #region schedule
    /** 前の作業が全部終わってから始める、として、それぞれが終わる日を計算する */
    static Map<String, Integer> finish(List<Task> tasks, String lateId, int late) {
        Map<String, Integer> finish = new LinkedHashMap<>();
        for (Task t : tasks) {   // 前の作業は、必ず上に書いてある
            int start = t.after().stream().mapToInt(finish::get).max().orElse(0);
            finish.put(t.id(), start + t.days() + (t.id().equals(lateId) ? late : 0));
        }
        return finish;
    }

    /** 全体を延ばさずに、何日まで遅れてよいか */
    static int slack(Task task, int end) {
        int days = 0;
        while (end(finish(PLAN, task.id(), days + 1)) == end) days++;
        return days;
    }
    // #endregion schedule

    static int end(Map<String, Integer> finish) {
        return finish.values().stream().mapToInt(Integer::intValue).max().orElse(0);
    }

    static void check(List<Task> tasks) {
        List<String> problems = new ArrayList<>();
        for (Task t : tasks) {
            if (t.days() > 15) problems.add(t.name() + ": " + t.days() + " 日は大きすぎる。途中で遅れに気づけない");
            if (t.deliverable().isEmpty()) problems.add(t.name() + ": 何ができたら終わりかが書かれていない");
            if (t.owner().isEmpty()) problems.add(t.name() + ": 担当者がいない");
        }
        System.out.println(problems.isEmpty() ? tasks.size() + " 件、問題なし" : String.join(System.lineSeparator(), problems));
    }
}
