import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

/**
 * 練習用の AP サーバー。Web サーバーの後ろで動き、自分に何が届いたかを答える
 *   java App.java 名前 ポート [ログインを置くフォルダ]
 */
public class App {
    static String name;
    static Path shared;                                             // null なら、自分のメモリに置く
    static final Map<String, String> memory = new ConcurrentHashMap<>();

    public static void main(String[] args) throws Exception {
        name = args[0];
        if (args.length > 2) shared = Path.of(args[2]);
        // 0.0.0.0 で待つのは、コンテナの中の Web サーバーから届くようにするため(練習用だけの設定)
        var server = HttpServer.create(new InetSocketAddress(Integer.parseInt(args[1])), 0);
        server.setExecutor(Executors.newCachedThreadPool());
        server.createContext("/", App::handle);
        server.start();
        System.out.println("起動しました");
    }

    static void handle(HttpExchange ex) {
        try (ex) {
            ex.getRequestBody().readAllBytes();
            String path = ex.getRequestURI().getPath();
            switch (path) {
                case "/health" -> reply(ex, 200, "OK");
                case "/order/", "/order/list" -> reply(ex, 200, name + ": 注文の一覧");
                // #region show
                case "/order/headers" -> reply(ex, 200, "Host: " + head(ex, "Host")
                        + "\nX-Forwarded-Proto: " + head(ex, "X-Forwarded-Proto")
                        + "\nX-Forwarded-For: " + (head(ex, "X-Forwarded-For").equals("なし") ? "なし" : "あり")
                        + "\nつないできた相手: Web サーバー");
                case "/order/done" -> {
                    // 自分がどんな URL で呼ばれたかは、ヘッダーでしか分からない
                    String proto = head(ex, "X-Forwarded-Proto").equals("なし") ? "http" : head(ex, "X-Forwarded-Proto");
                    ex.getResponseHeaders().set("Location", proto + "://" + head(ex, "Host") + "/order/list");
                    reply(ex, 302, "");
                }
                // #endregion show
                case "/order/slow" -> { Thread.sleep(3_000); reply(ex, 200, name + ": 3 秒かかった"); }
                case "/order/login" -> {
                    String id = UUID.randomUUID().toString();
                    save(id, "佐藤");
                    ex.getResponseHeaders().set("Set-Cookie", "SID=" + id + "; Path=/; HttpOnly");
                    reply(ex, 200, name + ": 佐藤さんがログインした");
                }
                case "/order/me" -> {
                    String user = load(ex);
                    if (user == null) reply(ex, 401, name + ": ログインしてください");
                    else reply(ex, 200, name + ": " + user + "さんの画面");
                }
                default -> reply(ex, 404, name + ": " + path + " はありません");
            }
        } catch (Exception e) {
            // 相手が待たずに切った
        }
    }

    static String head(HttpExchange ex, String key) {
        String v = ex.getRequestHeaders().getFirst(key);
        return v == null ? "なし" : v;
    }

    static void save(String id, String user) throws Exception {
        if (shared == null) memory.put(id, user);
        else Files.writeString(shared.resolve(id), user);
    }

    static String load(HttpExchange ex) throws Exception {
        for (String c : head(ex, "Cookie").split("; ")) {
            if (!c.startsWith("SID=")) continue;
            String id = c.substring(4);
            if (shared == null) return memory.get(id);
            if (id.matches("[0-9a-f-]{36}") && Files.exists(shared.resolve(id))) return Files.readString(shared.resolve(id));
        }
        return null;
    }

    static void reply(HttpExchange ex, int status, String body) throws Exception {
        byte[] b = (body.isEmpty() ? "" : body + "\n").getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        ex.sendResponseHeaders(status, b.length == 0 ? -1 : b.length);
        ex.getResponseBody().write(b);
    }
}
