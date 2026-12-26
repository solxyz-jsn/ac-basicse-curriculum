import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 画面遷移の表を読み、たどり着けない画面と、出られない画面を探す */
public class Main {
    record Move(String from, String trigger, String to) {
    }

    public static void main(String[] args) throws Exception {
        List<Move> moves = Files.readAllLines(Path.of("transitions.csv")).stream().skip(1)
                .map(line -> line.split(",")).map(c -> new Move(c[0], c[1], c[2])).toList();
        Set<String> screens = new LinkedHashSet<>();
        moves.forEach(m -> {
            screens.add(m.from());
            screens.add(m.to());
        });
        System.out.println("画面: " + screens);

        // #region check
        Map<String, Integer> clicks = reach(moves, "ログイン");
        System.out.println("# ログインからの回数");
        clicks.forEach((screen, n) -> System.out.println(n + " 回: " + screen));

        List<String> problems = new ArrayList<>();
        for (String s : screens) {
            if (!clicks.containsKey(s)) {
                problems.add("たどり着けない: " + s);
            }
            if (moves.stream().noneMatch(m -> m.from().equals(s) && !m.to().equals(s))) {
                problems.add("出られない: " + s);
            }
        }
        // #endregion check
        System.out.println("# 見つかった問題");
        problems.forEach(System.out::println);
        if (problems.isEmpty()) {
            System.out.println("なし");
        }
    }

    /** start から、何回の操作で行けるか */
    static Map<String, Integer> reach(List<Move> moves, String start) {
        Map<String, Integer> found = new LinkedHashMap<>(Map.of(start, 0));
        ArrayDeque<String> queue = new ArrayDeque<>(List.of(start));
        while (!queue.isEmpty()) {
            String now = queue.poll();
            for (Move m : moves) {
                if (m.from().equals(now) && !found.containsKey(m.to())) {
                    found.put(m.to(), found.get(now) + 1);
                    queue.add(m.to());
                }
            }
        }
        return found;
    }
}
