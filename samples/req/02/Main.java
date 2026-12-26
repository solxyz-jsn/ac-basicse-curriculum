import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** 業務の流れの表を読み、作業の時間、受け渡しの回数、行き先のない分かれ道を数える */
public class Main {
    record Step(String no, String who, String work, int minutes, String tool, String next) {
        /** 「はい:4|いいえ:」を {"はい:4", "いいえ:"} に分ける。分かれ道がなければ 1 つ */
        String[] exits() { return next.split("\\|"); }
    }

    public static void main(String[] args) throws Exception {
        for (String file : List.of("as-is.csv", "to-be.csv")) {
            List<Step> steps = Files.readAllLines(Path.of(file)).stream().skip(1).map(line -> line.split(",", -1))
                    .map(c -> new Step(c[0], c[1], c[2], Integer.parseInt(c[3]), c[4], c[5])).toList();
            print(file, steps);
        }
    }

    static void print(String file, List<Step> steps) {
        // #region measure
        int minutes = steps.stream().mapToInt(Step::minutes).sum();
        int handoffs = 0;   // 人から人へ渡す回数。止まるのは、作業の中ではなく、渡すところ
        Set<String> systems = new LinkedHashSet<>();
        List<String> open = new ArrayList<>();
        for (Step step : steps) {
            if (step.tool().contains("システム") && !step.who().equals("システム")) systems.add(step.tool());
            for (String exit : step.exits()) {
                String to = exit.contains(":") ? exit.substring(exit.indexOf(':') + 1) : exit;
                if (to.isEmpty()) open.add(step.no() + " " + step.work() + " → 「" + exit.replace(":", "") + "」のとき、どうする?");
                boolean passed = steps.stream().anyMatch(n -> n.no().equals(to) && !n.who().equals(step.who())
                        && !n.who().equals("システム") && !step.who().equals("システム"));
                if (passed) handoffs++;
            }
        }
        // #endregion measure
        System.out.println("== " + file);
        System.out.println("作業の時間の合計: " + minutes + " 分(すべての道を通ったとして)");
        System.out.println("人から人へ直接渡す回数: " + handoffs);
        System.out.println("人が入力するシステム: " + systems);
        System.out.println("行き先のない分かれ道: " + open.size());
        open.forEach(o -> System.out.println("  " + o));
    }
}
