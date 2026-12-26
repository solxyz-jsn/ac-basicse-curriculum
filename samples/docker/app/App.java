import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.DriverManager;

/** 練習用のアプリ。DB にある商品の数を答える */
public class App {
    static String env(String key, String other) { return System.getenv().getOrDefault(key, other); }

    public static void main(String[] args) throws Exception {
        String url = env("DB_URL", "");
        if (!url.isEmpty()) {
            // 起動のときに DB が要る。つながらなければ、そこで終わる
            try (var con = DriverManager.getConnection(url, env("DB_USER", ""), env("DB_PASSWORD", ""))) {
                System.out.println("DB につながった");
            } catch (Exception e) {
                System.out.println("DB につながらないので終わる");
                System.exit(1);
            }
        }
        var server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", ex -> {
            try (ex) {
                byte[] b = (body(url) + "\n").getBytes(StandardCharsets.UTF_8);
                ex.sendResponseHeaders(200, b.length);
                ex.getResponseBody().write(b);
            }
        });
        // #region stop
        // 「終わってください」と言われたら、処理中のものを終えてから止まる
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("終わる準備: 新しい注文を受けず、処理中のものを待つ");
            server.stop(1);
            System.out.println("きれいに終わった");
        }));
        // #endregion stop
        server.start();
        System.out.println("起動した");
    }

    static String body(String url) {
        if (url.isEmpty()) return "DB なし";
        try (var con = DriverManager.getConnection(url, env("DB_USER", ""), env("DB_PASSWORD", ""));
             var rs = con.createStatement().executeQuery("SELECT count(*) FROM item")) {
            rs.next();
            return "商品 " + rs.getInt(1) + " 件";
        } catch (Exception e) {
            return "DB のエラー: " + e.getMessage();
        }
    }
}
