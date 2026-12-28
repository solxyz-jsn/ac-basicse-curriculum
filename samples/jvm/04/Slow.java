import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** 取引先 40,000 件の重複を調べる。CPU を使い続ける処理のどこが重いかを、JFR で見つける */
public class Slow {
    public static void main(String[] args) {
        Random random = new Random(1);
        List<String> codes = new ArrayList<>();
        for (int i = 0; i < 40_000; i++) codes.add("C" + random.nextInt(1_000_000));
        System.out.println("重複を除いた件数: " + unique(codes).size());
        System.out.println("名寄せ用の文字の数: " + normalize(codes).length());
    }

    /** List の contains は、見つかるまで先頭から順に比べる */
    static List<String> unique(List<String> codes) {
        List<String> result = new ArrayList<>();
        for (String code : codes) {
            if (!result.contains(code)) result.add(code);
        }
        return result;
    }

    static String normalize(List<String> codes) {
        StringBuilder text = new StringBuilder();
        for (String code : codes) text.append(code.toLowerCase());
        return text.toString();
    }
}
