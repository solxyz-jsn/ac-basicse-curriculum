import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeSet;

/** 設計書のメッセージ一覧(messages.csv)と、コードの一覧(ErrorCode)を比べる */
public class Main {
    enum ErrorCode {
        E001("明細を 1 件以上入力してください"),
        E002("数量は 1〜99 で入力してください"),
        E003("得意先が見つかりません"),
        E004("在庫が足りません"),
        E006("締め処理中は登録できません");

        final String message;

        ErrorCode(String message) {
            this.message = message;
        }
    }

    public static void main(String[] args) throws IOException {
        Map<String, String> design = new LinkedHashMap<>();
        for (String line : Files.readAllLines(Path.of("messages.csv")).stream().skip(1).toList()) {
            String[] c = line.split(",", 2);
            design.put(c[0], c[1]);
        }
        Map<String, String> code = new LinkedHashMap<>();
        for (ErrorCode e : ErrorCode.values()) {
            code.put(e.name(), e.message);
        }

        TreeSet<String> all = new TreeSet<>(design.keySet());
        all.addAll(code.keySet());
        int differences = 0;
        for (String key : all) {
            String d = design.get(key);
            String c = code.get(key);
            if (d != null && d.equals(c)) {
                continue;
            }
            differences++;
            System.out.println(key);
            System.out.println("  設計書: " + (d == null ? "(ない)" : d));
            System.out.println("  コード: " + (c == null ? "(ない)" : c));
        }
        System.out.println("違い " + differences + " 件");
    }
}
