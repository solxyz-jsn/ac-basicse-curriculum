import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.regex.Pattern;

/** コードから起こした設計書の下書きを、元のコードを動かして確かめる。下書きは「AI が書きそうなもの」として、教材用に書いた例 */
public class Main {
    // #region old
    /** 2008 年からあるコード(架空)。設計書はない */
    static int calcPt(int kin, String kbn, int dd) {
        int pt = kin / 100;
        if (pt > 5000) pt = 5000;
        if ("G".equals(kbn)) pt = pt * 2;
        if (dd == 20 && kin >= 1000) pt = pt + 500;
        return pt;
    }
    // #endregion old

    public static void main(String[] args) throws Exception {
        // #region check
        var result = new LinkedHashMap<String, String>();
        for (var m : Pattern.compile("(?m)^\\| (D\\d+) \\| (.*) \\|").matcher(Files.readString(Path.of("doc-draft.md"))).results().toList()) {
            result.put(m.group(1), "？ 動かして確かめる例がない: " + m.group(2));
        }
        for (String s : Files.readAllLines(Path.of("claims.csv")).stream().skip(1).toList()) {
            String[] c = s.split(",");
            int want = Integer.parseInt(c[4]), got = calcPt(Integer.parseInt(c[1]), c[2], Integer.parseInt(c[3]));
            String now = want == got ? "○ コードと合う"
                    : "× 合わない: " + c[1] + " 円、区分 " + c[2] + "、" + c[3] + " 日 → 下書き " + want + "、コード " + got;
            if (!result.get(c[0]).startsWith("×")) result.put(c[0], now);
        }
        // #endregion check
        result.forEach((id, r) -> System.out.println(id + " " + r));
    }
}
