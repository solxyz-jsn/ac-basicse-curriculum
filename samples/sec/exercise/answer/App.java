import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** 申請システム。5 つの穴を直した例。ログインした人は、見本として X-User ヘッダーで受け取る */
public class App {
    record Application(int id, String owner, String title) {}

    static final Map<Integer, Application> DATA = Map.of(
            1, new Application(1, "sato", "備品の購入"),
            2, new Application(2, "tanaka", "休暇の申請"));
    static Path files;

    public static void main(String[] args) throws Exception {
        files = Files.createTempDirectory("app").resolve("files");
        Files.createDirectories(files);
        Files.writeString(files.resolve("quote.txt"), "見積書");
        Files.writeString(files.getParent().resolve("secret.txt"), "公開していない設定");

        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", Integer.parseInt(args[0])), 0);
        server.createContext("/", App::handle);
        server.start();
    }

    static void handle(HttpExchange ex) throws IOException {
        try {
            var p = params(ex);
            String user = ex.getRequestHeaders().getFirst("X-User");
            switch (ex.getRequestURI().getPath()) {
                case "/applications" -> show(ex, user, p);
                case "/search" -> send(ex, 200, "<p>「" + escape(p.getOrDefault("q", "")) + "」の結果: 0 件</p>");
                case "/files" -> file(ex, p.getOrDefault("name", ""));
                case "/login" -> {
                    ex.getResponseHeaders().set("Location", safeNext(p.get("next")));
                    send(ex, 302, "");
                }
                default -> send(ex, 404, "ありません");
            }
        } catch (Exception e) {
            e.printStackTrace();                 // 中身は、サーバーのログだけに出す
            send(ex, 500, "エラーが起きました");
        }
    }

    static void show(HttpExchange ex, String user, Map<String, String> p) throws IOException {
        String id = p.getOrDefault("id", "");
        if (!id.matches("[0-9]{1,9}")) {
            send(ex, 400, "番号が正しくありません");
            return;
        }
        Application a = DATA.get(Integer.parseInt(id));
        // ないときと、他人のものを、同じ返事にする。番号があるかどうかも教えない
        if (a == null || !a.owner().equals(user)) send(ex, 404, "ありません");
        else send(ex, 200, a.title());
    }

    static void file(HttpExchange ex, String name) throws IOException {
        Path p = files.resolve(name).normalize();
        if (!name.matches("[A-Za-z0-9_-]+\\.txt") || !p.startsWith(files) || !Files.exists(p)) send(ex, 404, "ありません");
        else send(ex, 200, Files.readString(p));
    }

    static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    /** 自分のサイトの中だけを許す。「//evil.example」も、ブラウザーは外の URL だと考える */
    static String safeNext(String next) {
        return next != null && next.matches("/[A-Za-z0-9][A-Za-z0-9/?=&_-]*") ? next : "/";
    }

    static Map<String, String> params(HttpExchange ex) {
        var map = new HashMap<String, String>();
        String query = ex.getRequestURI().getRawQuery();
        if (query == null) return map;
        for (String kv : query.split("&")) {
            String[] a = kv.split("=", 2);
            map.put(a[0], URLDecoder.decode(a[1], StandardCharsets.UTF_8));
        }
        return map;
    }

    static void send(HttpExchange ex, int status, String body) throws IOException {
        byte[] b = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(status, b.length == 0 ? -1 : b.length);
        if (b.length > 0) ex.getResponseBody().write(b);
        ex.close();
    }
}
