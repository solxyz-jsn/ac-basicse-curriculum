import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** 要件の一覧を点検する: あいまいな言葉、元の作業、確かめ方。最後に、要件のない作業を探す */
public class Main {
    static final List<String> VAGUE = List.of("など", "すぐに", "使いやすく", "適切に", "柔軟に", "できるだけ", "大量", "必要に応じて");

    record Req(String id, String kind, String text, String source, String test) {}

    public static void main(String[] args) throws Exception {
        List<Req> reqs = Files.readAllLines(Path.of("requirements.csv")).stream().skip(1)
                .map(line -> line.split(",", -1)).map(c -> new Req(c[0], c[1], c[2], c[3], c[4])).toList();
        // #region check
        int ok = 0;
        for (Req r : reqs) {
            List<String> problems = new ArrayList<>();
            VAGUE.stream().filter(r.text()::contains).forEach(w -> problems.add("人によって受け取り方が違う「" + w + "」"));
            if (r.source().isEmpty()) problems.add("どの作業のためか分からない");
            if (r.test().isEmpty()) problems.add("できたことを確かめられない");
            if (problems.isEmpty()) ok++;
            else System.out.println(r.id() + " " + r.text() + "\n    " + String.join("\n    ", problems));
        }
        // 逆向き: 人の作業なのに、要件が 1 つもないもの
        Set<String> covered = new TreeSet<>();
        reqs.forEach(r -> covered.add(r.source().replace("To-Be ", "")));
        Files.readAllLines(Path.of("../02/to-be.csv")).stream().skip(1).map(line -> line.split(","))
                .filter(c -> !covered.contains(c[0])).forEach(c -> System.out.println("要件がない作業: " + c[0] + " " + c[1] + " " + c[2]));
        // #endregion check
        System.out.println("指摘なし: " + ok + " / " + reqs.size() + " 件");
    }
}
