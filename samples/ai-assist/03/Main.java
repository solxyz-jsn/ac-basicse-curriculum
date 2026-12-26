import java.util.List;
import java.util.regex.Pattern;

/** ログを AI に見せる前に、個人情報などを置き換える。それでも残るものがあることを確かめる */
public class Main {
    static final List<String> LOG = List.of(
            "14:20:31 ERROR 受注登録に失敗 得意先=青葉商事 tel=03-0000-0001 user=sato@example.com",
            "14:20:31 INFO  接続先 jdbc:postgresql://10.0.0.12:5432/orders",
            "14:20:32 INFO  備考: 青葉商事の佐藤部長(携帯 090 0000 0002)へ折り返し",
            "14:20:33 ERROR java.nio.charset.UnmappableCharacterException: Input length = 1");

    static final List<String> CUSTOMERS = List.of("青葉商事", "若松工業");

    static String mask(String line) {
        String s = line;
        for (String name : CUSTOMERS) {
            s = s.replace(name, "<得意先>");
        }
        s = Pattern.compile("\\d{2,4}-\\d{2,4}-\\d{4}").matcher(s).replaceAll("<電話>");
        s = Pattern.compile("[\\w.]+@[\\w.]+").matcher(s).replaceAll("<メール>");
        s = Pattern.compile("\\d+\\.\\d+\\.\\d+\\.\\d+").matcher(s).replaceAll("<IP>");
        return s;
    }

    public static void main(String[] args) {
        LOG.forEach(line -> System.out.println(mask(line)));
    }
}
