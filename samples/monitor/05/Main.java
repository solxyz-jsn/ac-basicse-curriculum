import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** 時系列から時間を計算し、報告書に抜けや、あいまいな言葉がないかを点検する */
public class Main {
    public static void main(String[] args) throws IOException {
        Map<String, LocalDateTime> at = new LinkedHashMap<>();
        for (String line : Files.readAllLines(Path.of("timeline.csv")).stream().skip(1).toList()) {
            String[] cells = line.split(",");
            at.put(cells[1], LocalDateTime.parse(cells[0]));
        }
        System.out.println("== 時間の内訳");
        print("業務に影響した時間", at.get("影響開始"), at.get("復旧"));
        print("  気づくまで", at.get("影響開始"), at.get("検知"));
        print("  動き出すまで", at.get("検知"), at.get("着手"));
        print("  原因が分かるまで", at.get("着手"), at.get("原因判明"));
        print("  直すまで", at.get("原因判明"), at.get("復旧"));
        print("影響が出る前に、気づけた時間", at.get("発生"), at.get("影響開始"));

        for (String file : List.of("report_bad.txt", "report_good.txt")) {
            System.out.println("== " + file);
            List<String> problems = check(Files.readString(Path.of(file)));
            System.out.println(problems.isEmpty() ? "指摘なし" : String.join("\n", problems));
        }
    }

    static void print(String name, LocalDateTime from, LocalDateTime to) {
        System.out.println(name + ": " + Duration.between(from, to).toMinutes() + " 分");
    }

    // #region check
    static List<String> check(String report) {
        Map<String, String> needed = new LinkedHashMap<>();
        needed.put("影響した時間が、何時から何時までか書かれていない", "\\d+:\\d+ から \\d+:\\d+");
        needed.put("影響の件数がない", "\\d+ 件");
        needed.put("根本原因がない", "根本原因");
        needed.put("気づくのが遅れた理由がない", "発見の遅れ");
        needed.put("対処が、暫定と恒久に分かれていない", "暫定[\\s\\S]*恒久");
        needed.put("再発防止に、担当と期限がない", "【再発防止】[\\s\\S]*担当");
        List<String> problems = new java.util.ArrayList<>();
        needed.forEach((message, regex) -> {
            if (!Pattern.compile(regex).matcher(report).find()) problems.add("抜け: " + message);
        });
        for (String word : List.of("注意し", "徹底", "確認不足")) {
            if (report.contains(word)) problems.add("人の心がけに頼っている: 「" + word + "」");
        }
        return problems;
    }
    // #endregion check
}
