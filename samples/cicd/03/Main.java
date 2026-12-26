import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.TreeSet;

/** 環境ごとの設定を、配る前に見比べる。起動のときに、足りないものを確かめる */
public class Main {
    static Properties load(String env) throws Exception {
        var p = new Properties();
        p.load(new StringReader(Files.readString(Path.of("envs", env + ".properties"))));
        return p;
    }

    // #region compare
    /** 1 つの環境にしかない名前と、ファイルに直接書かれた秘密を探す */
    static void compare(List<String> envs) throws Exception {
        var keys = new TreeSet<String>();
        for (String e : envs) keys.addAll(load(e).stringPropertyNames());
        for (String e : envs) {
            var p = load(e);
            for (String k : keys) {
                if (p.getProperty(k) == null) System.out.println("  " + e + " に " + k + " がない");
            }
            String pw = p.getProperty("db.password", "");
            if (!pw.startsWith("${")) System.out.println("  " + e + " の db.password が、ファイルに直接書かれている");
        }
    }
    // #endregion compare

    // #region boot
    /** 環境変数で埋め、足りないものがあれば、全部まとめて知らせて止まる */
    static Properties boot(String env, Map<String, String> vars) throws Exception {
        var p = load(env);
        var ng = new TreeSet<String>();
        for (String k : p.stringPropertyNames()) {
            String v = p.getProperty(k);
            if (!v.startsWith("${")) continue;
            String name = v.substring(2, v.length() - 1);
            if (vars.get(name) == null) ng.add("環境変数 " + name);
            else p.setProperty(k, vars.get(name));
        }
        if (p.getProperty("mail.enabled").equals("true") && p.getProperty("mail.from") == null) {
            ng.add("mail.from(mail.enabled=true のときに要る)");
        }
        if (!ng.isEmpty()) throw new IllegalStateException(env + " の設定が足りない: " + String.join("、", ng));
        return p;
    }
    // #endregion boot

    static void show(String env, Map<String, String> vars) {
        try {
            var p = boot(env, vars);
            System.out.println("  起動した: " + p.getProperty("db.url") + "、password=" + "*".repeat(4));
        } catch (Exception e) {
            System.out.println("  起動しない: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("# 1 配る前に、3 つの環境の設定を見比べる");
        compare(List.of("dev", "staging", "production"));
        System.out.println("# 2 同じプログラムを、違う設定で起動する");
        show("dev", Map.of("DB_PASSWORD", "dev-pass"));
        show("staging", Map.of("DB_PASSWORD", "stg-pass"));
        show("staging", Map.of());
        show("production", Map.of("DB_PASSWORD", "prod-pass"));
    }
}
