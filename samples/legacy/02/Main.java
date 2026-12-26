import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Seasar2 の 2 つの約束ごとをまねる。名前から決まる呼び先と、そのままでも動く SQL(2Way SQL) */
public class Main {
    // #region name
    /** SAStruts:アドレスから、クラスとメソッドが決まる。設定のファイルには、どこにも書いていない */
    static String target(String url) {
        String[] p = url.substring(1).split("/");
        String cls = Character.toUpperCase(p[0].charAt(0)) + p[0].substring(1) + "Action";
        return cls + "." + (p.length > 1 ? p[1] : "index") + "()";
    }
    // #endregion name

    static final Pattern IF = Pattern.compile("/\\*IF (\\w+) != null\\*/(.*?)/\\*END\\*/", Pattern.DOTALL);
    static final Pattern BIND = Pattern.compile("/\\*(\\w+)\\*/('[^']*'|[0-9]+)");
    static final Pattern BEGIN = Pattern.compile("/\\*BEGIN\\*/WHERE(.*?)/\\*END\\*/\\s*(?=ORDER)", Pattern.DOTALL);

    // #region twoway
    /** コメントの中の印を読み、条件を選び、見本の値を ? に置き換える */
    static String build(String sql, Map<String, Object> cond, List<Object> args) {
        sql = IF.matcher(sql).replaceAll(m -> cond.get(m.group(1)) == null ? "" : m.group(2).replace("$", "\\$"));
        sql = BEGIN.matcher(sql).replaceAll(m -> {
            String body = m.group(1).strip().replaceFirst("^AND ", "");     // 先頭に残った AND を外す
            return body.isEmpty() ? "" : "WHERE " + body + "\n";
        });
        return BIND.matcher(sql).replaceAll(m -> {
            args.add(cond.get(m.group(1)));
            return "?";
        });
    }
    // #endregion twoway

    public static void main(String[] args) throws Exception {
        System.out.println("# アドレスから、呼び先を求める");
        for (String url : List.of("/order", "/order/search", "/customer/edit")) System.out.println("  " + url + " → " + target(url));

        String file = Files.readString(Path.of("OrderDao_search.sql"));
        System.out.println("# 条件で変わる SQL");
        for (var c : List.of(Map.of(), Map.of("customer", "若松%"), Map.of("minAmount", 50000), Map.of("customer", "若松%", "minAmount", 50000))) {
            var cond = new HashMap<String, Object>();
            c.forEach((k, v) -> cond.put(k.toString(), v));
            var bind = new ArrayList<>();
            String sql = build(file, cond, bind).replaceAll("\\s+", " ").strip();
            System.out.println("  条件 " + (cond.isEmpty() ? "なし" : String.join("、", cond.keySet().stream().sorted().toList())));
            System.out.println("    " + sql.substring(sql.indexOf("FROM")) + "  " + bind);
        }
        System.out.println("# 印を無視して、そのまま動かしたとき(psql などに貼った場合)");
        System.out.println("    " + file.replaceAll("/\\*.*?\\*/", "").replaceAll("\\s+", " ").strip());
    }
}
