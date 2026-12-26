import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 作ってもらったデータが、依頼した条件を満たすかを確かめる */
public class Main {
    static void check(String name, boolean ok) {
        System.out.println((ok ? "OK " : "NG ") + name);
    }

    static int length(String s) {
        return s.codePointCount(0, s.length());
    }

    public static void main(String[] args) throws IOException {
        List<String[]> rows = Files.readAllLines(Path.of("customers.csv")).stream()
                .skip(1).map(line -> line.split(",", -1)).toList();
        Set<String> codes = new HashSet<>();
        rows.forEach(r -> codes.add(r[0]));

        check("8 件ある", rows.size() == 8);
        check("コードが重ならない", codes.size() == rows.size());
        check("名前は 1〜20 文字", rows.stream().allMatch(r -> length(r[1]) >= 1 && length(r[1]) <= 20));
        check("20 文字ちょうどの名前がある", rows.stream().anyMatch(r -> length(r[1]) == 20));
        check("「髙」を含む名前がある", rows.stream().anyMatch(r -> r[1].contains("髙")));
        check("電話番号は 03-0000- で始まる", rows.stream().allMatch(r -> r[2].startsWith("03-0000-")));
    }
}
