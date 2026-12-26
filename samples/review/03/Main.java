import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** 作業ごとの「残り時間」から、終わる見込みを出す */
public class Main {
    record Task(String name, int estimate, int spent, int remaining) {}

    public static void main(String[] args) throws IOException {
        int hoursLeft = 8;  // 期限まで、あと 1 日
        List<Task> tasks = Files.readAllLines(Path.of("tasks.csv")).stream().skip(1)
                .map(line -> line.split(","))
                .map(c -> new Task(c[0], Integer.parseInt(c[1]), Integer.parseInt(c[2]), Integer.parseInt(c[3])))
                .toList();

        int estimate = tasks.stream().mapToInt(Task::estimate).sum();
        int spent = tasks.stream().mapToInt(Task::spent).sum();
        int remaining = tasks.stream().mapToInt(Task::remaining).sum();
        int done = tasks.stream().filter(t -> t.remaining() == 0).mapToInt(Task::estimate).sum();

        System.out.println("使った時間 ÷ 見積     : " + spent * 100 / estimate + " %");
        System.out.println("終わった作業の見積の割合: " + done * 100 / estimate + " %");
        System.out.println("残り時間の合計          : " + remaining + " 時間");
        System.out.println("期限までに使える時間    : " + hoursLeft + " 時間");
        System.out.println(remaining > hoursLeft
                ? "→ " + (remaining - hoursLeft) + " 時間足りない"
                : "→ 間に合う");
        for (Task t : tasks) {
            int over = t.spent() + t.remaining() - t.estimate();
            if (over > 0) {
                System.out.println("   見積を超える: " + t.name() + " +" + over + " 時間");
            }
        }
    }
}
