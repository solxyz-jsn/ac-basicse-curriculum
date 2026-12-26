import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

/** レビューの指摘の一覧から、次の会議で話すことを選ぶ */
public class Main {
    record Issue(String id, LocalDate found, String doc, String kind, String text, String owner, LocalDate due, String state) {
    }

    public static void main(String[] args) throws Exception {
        LocalDate today = LocalDate.of(2026, 12, 11);
        List<Issue> issues = Files.readAllLines(Path.of("review.csv")).stream().skip(1).map(l -> l.split(","))
                .map(c -> new Issue(c[0], LocalDate.parse(c[1]), c[2], c[3], c[4], c[5], LocalDate.parse(c[6]), c[7])).toList();

        // #region agenda
        List<Issue> open = issues.stream().filter(i -> !i.state().equals("完了")).toList();
        System.out.println("# 期限を過ぎている(" + today + " の時点)");
        open.stream().filter(i -> i.due().isBefore(today))
                .forEach(i -> System.out.println(i.id() + " " + i.owner() + " " + i.due() + " " + i.text()));

        System.out.println("# 変更の要望。費用と期日を一緒に決める");
        open.stream().filter(i -> i.kind().equals("変更"))
                .forEach(i -> System.out.println(i.id() + " " + i.text()));
        // #endregion agenda

        System.out.println("# 残っている指摘の、設計書ごとの数");
        open.stream().collect(Collectors.groupingBy(Issue::doc, TreeMap::new, Collectors.counting()))
                .forEach((doc, n) -> System.out.println(doc + ": " + n));
    }
}
