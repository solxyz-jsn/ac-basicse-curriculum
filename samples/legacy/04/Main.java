import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;

/** 画面から DB の表まで、ソースの文字を追って対応表を作る。動かさずに調べる小さな道具 */
public class Main {
    static final Path OLD = Path.of("old");
    static final Pattern SQL_ID = Pattern.compile("(?:select|update)\\(\"(\\w+)\"");
    static final Pattern CALL = Pattern.compile("callLogic\\(\"([\\w.]+)\"");
    static final Pattern UNKNOWN = Pattern.compile("(?:select|update)\\((?!\")(\\w+)");
    static final Pattern TABLE = Pattern.compile("(?:FROM|JOIN|INTO|UPDATE)\\s+([TM]_\\w+)");
    static final Map<String, String> sqls = new TreeMap<>();
    static final TreeSet<String> used = new TreeSet<>();

    // #region follow
    /** クラスを開き、使う SQL と、さらに呼ぶ先を追う */
    static void follow(String cls, String indent, List<String> todo) throws Exception {
        String src = Files.readString(OLD.resolve(cls.substring(cls.lastIndexOf('.') + 1) + ".java"));
        System.out.println(indent + cls);
        SQL_ID.matcher(src).results().map(m -> m.group(1)).forEach(id -> {
            used.add(id);
            String sql = sqls.get(id);
            var tables = TABLE.matcher(sql).results().map(m -> m.group(1)).toList();
            System.out.println(indent + "  " + id + "  " + sql.substring(0, sql.indexOf(' ')) + " " + String.join("、", tables));
        });
        UNKNOWN.matcher(src).results().forEach(m -> todo.add(cls + " の変数 " + m.group(1)));   // 文字では追えない
        for (var m : CALL.matcher(src).results().toList()) follow(m.group(1), indent + "  ", todo);
    }
    // #endregion follow

    public static void main(String[] args) throws Exception {
        for (String line : Files.readAllLines(OLD.resolve("sql.txt"))) {
            String[] p = line.split("=", 2);
            sqls.put(p[0], p[1]);
        }
        var todo = new ArrayList<String>();
        for (String line : Files.readAllLines(OLD.resolve("screen.properties"))) {
            if (line.startsWith("#")) continue;
            String[] p = line.split("=");
            System.out.println("画面 " + p[0]);
            follow(p[1], "  ", todo);
        }
        System.out.println("文字では追えなかった所 " + todo);
        var unused = new TreeSet<>(sqls.keySet());
        unused.removeAll(used);
        System.out.println("どこからも見つからなかった SQL " + unused);
    }
}
