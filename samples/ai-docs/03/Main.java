import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/** 設計書の中の、読む人(と AI)が推測することになる所を探す */
public class Main {
    // #region words
    static final Map<String, String> WORDS = new LinkedHashMap<>();
    static {
        WORDS.put("〃|同上|同左", "表の並びが変わると、指すものが変わる");
        WORDS.put("適切|適宜|なるべく|原則|基本的に|必要に応じて", "人によって、違う意味に取る");
        WORDS.put("など|等", "ほかに何があるか、分からない");
        WORDS.put("別紙|上図|下図|別途", "そのものが、ここにない");
        WORDS.put("赤字|黄色|網掛け|取り消し線", "色や線は、文字にすると消える");
    }
    // #endregion words

    static int lint(String file) throws Exception {
        int no = 0, count = 0;
        for (String line : Files.readAllLines(Path.of(file))) {
            no++;
            for (var w : WORDS.entrySet()) {
                for (var m : Pattern.compile(w.getKey()).matcher(line).results().toList()) {
                    System.out.println("  " + no + " 行目「" + m.group() + "」: " + w.getValue());
                    count++;
                }
            }
            if (line.startsWith(",,,,")) { System.out.println("  " + no + " 行目: 結合した欄の続き。どの項目の話か分からない"); count++; }
        }
        return count;
    }

    public static void main(String[] args) throws Exception {
        for (String f : args.length > 0 ? args : new String[] {"excel.csv", "spec.md"}) {
            System.out.println("# " + f);
            System.out.println("  推測になる所 " + lint(f) + " か所");
        }
    }
}
