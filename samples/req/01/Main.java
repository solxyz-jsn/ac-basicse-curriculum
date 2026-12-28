import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.stream.Collectors;

/** ヒアリングの答えを項目ごとに並べ、食い違い、裏付けのない答え、1 人にしか聞いていない項目を探す */
public class Main {
    record Answer(String topic, String who, String text, String kind, String proof) {}

    public static void main(String[] args) throws Exception {
        List<Answer> answers = Files.readAllLines(Path.of("answers.csv")).stream().skip(1)
                .map(line -> line.split(",", -1)).map(c -> new Answer(c[0], c[1], c[2], c[3], c[4])).toList();
        Map<String, List<Answer>> byTopic = answers.stream()
                .collect(Collectors.groupingBy(Answer::topic, LinkedHashMap::new, Collectors.toList()));

        // #region check
        List<String> next = new ArrayList<>();
        byTopic.forEach((topic, list) -> {
            if (list.size() == 1) next.add("1 人にしか聞いていない: " + topic + "(" + list.get(0).who() + ")");
            if (list.stream().map(Answer::text).distinct().count() > 1) {
                next.add("答えが違う: " + topic + "\n" + list.stream()
                        .map(a -> "    " + a.who() + "[" + a.kind() + "]" + a.text()).collect(Collectors.joining("\n")));
            }
        });
        for (Answer a : answers) {
            if (a.proof().isEmpty()) next.add("裏付けがない: " + a.topic() + "(" + a.who() + ")「" + a.text() + "」");
        }
        // #endregion check
        System.out.println("次に確かめること: " + next.size() + " 件");
        next.forEach(System.out::println);
    }
}
