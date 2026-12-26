import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** 申請システム。わざと穴を開けてある。ログインした人は、見本として X-User ヘッダーで受け取る */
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
                case "/search" -> send(ex, 200, "<p>「" + p.get("q") + "」の結果: 0 件</p>");
                case "/files" -> send(ex, 200, Files.readString(files.resolve(p.get("name"))));
                case "/login" -> {
                    ex.getResponseHeaders().set("Location", p.getOrDefault("next", "/"));
                    send(ex, 302, "");
                }
                default -> send(ex, 404, "ありません");
            }
        } catch (Exception e) {
            var w = new StringWriter();
            e.printStackTrace(new PrintWriter(w));
            send(ex, 500, w.toString());
        }
    }

    static void show(HttpExchange ex, String user, Map<String, String> p) throws IOException {
        Application a = DATA.get(Integer.parseInt(p.get("id")));
        if (a == null) send(ex, 404, "ありません");
        else send(ex, 200, a.title());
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
