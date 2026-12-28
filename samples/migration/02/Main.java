import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 切替の作業表から、終わる時刻と、遅れると全体が遅れる作業の並びを求める */
public class Main {
    static final LocalTime START = LocalTime.of(20, 0);   // 土曜 20:00 に開始
    static final int LIMIT = 9 * 60;                       // 日曜 5:00 までに終わらせたい

    record Task(String no, String work, List<String> before, int[] minutes) {}

    public static void main(String[] args) throws Exception {
        List<Task> tasks = Files.readAllLines(Path.of("tasks.csv")).stream().skip(1).map(line -> line.split(","))
                .map(c -> new Task(c[0], c[1], c[3].isEmpty() ? List.of() : List.of(c[3].split(" ")),
                        new int[]{Integer.parseInt(c[4]), Integer.parseInt(c[5]), Integer.parseInt(c[6])})).toList();
        String[] names = {"予定", "リハーサル 1 回目", "リハーサル 2 回目"};
        for (int i = 0; i < names.length; i++) plan(names[i], tasks, i);
    }

    // #region plan
    static void plan(String name, List<Task> tasks, int column) {
        Map<String, Integer> end = new HashMap<>();
        Map<String, Task> waitedFor = new HashMap<>();   // どの作業を待って始まったか
        Map<String, Task> byNo = new HashMap<>();
        for (Task task : tasks) {                        // 表は、前の作業が必ず上に来る順
            byNo.put(task.no(), task);
            int start = 0;
            for (String before : task.before()) {
                if (end.get(before) > start || waitedFor.get(task.no()) == null) {
                    start = end.get(before);
                    waitedFor.put(task.no(), byNo.get(before));
                }
            }
            end.put(task.no(), start + task.minutes()[column]);
        }
        Task last = tasks.getLast();
        int total = end.get(last.no());
        List<String> path = new ArrayList<>();
        for (Task t = last; t != null; t = waitedFor.get(t.no())) path.addFirst(t.no());
        System.out.println(name + ": " + total / 60 + " 時間 " + total % 60 + " 分。終わり "
                + START.plusMinutes(total) + "(" + (total <= LIMIT ? "余り " + (LIMIT - total) : "超過 " + (total - LIMIT)) + " 分)");
        System.out.println("  遅れると全体が遅れる並び: " + String.join(" → ", path));
    }
    // #endregion plan
}
