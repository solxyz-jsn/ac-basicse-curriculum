import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executors;

/** 受注アプリをいろいろな形で壊し、5 種類の監視のうち、どれが気づくかを調べる */
public class Main {
    enum Trouble { なし, プロセスが落ちた, DBにつながらない, 画面が固まった, 検索結果が空 }

    static volatile Trouble trouble = Trouble.なし;
    static HttpServer app;
    static final HttpClient client = HttpClient.newHttpClient();

    public static void main(String[] args) throws Exception {
        for (Trouble t : Trouble.values()) {
            trouble = t;
            start();
            if (t == Trouble.プロセスが落ちた) app.stop(0);
            System.out.println("== " + t);
            checks().forEach((name, ok) -> System.out.println("  " + (ok ? "正常 " : "異常 ") + name));
            app.stop(0);
        }
        System.exit(0);  // 固まらせたスレッドが残っているので、終わらせる
    }

    // #region checks
    static Map<String, Boolean> checks() {
        Map<String, Boolean> result = new LinkedHashMap<>();
        result.put("ポート(つながるか)", portOpen());
        result.put("/health(アプリが返事をするか)", status("/health") == 200);
        result.put("/health/ready(DB も使えるか)", status("/health/ready") == 200);
        result.put("受注一覧の画面(200 が返るか)", status("/orders") == 200);
        result.put("受注一覧の画面(中身に受注番号があるか)", body("/orders").contains("A0001"));
        return result;
    }
    // #endregion checks

    static void start() throws Exception {
        app = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        app.setExecutor(Executors.newCachedThreadPool());
        page("/health", () -> new Page(200, "UP"));
        page("/health/ready", () -> trouble == Trouble.DBにつながらない ? new Page(503, "DB DOWN") : new Page(200, "UP"));
        page("/orders", () -> switch (trouble) {
            // 例外を画面で捕まえ、「しばらくお待ちください」を 200 で返している
            case DBにつながらない -> new Page(200, "ただいま混み合っています");
            case 画面が固まった -> { Thread.sleep(60_000); yield null; }
            case 検索結果が空 -> new Page(200, "<h1>受注一覧</h1>0 件");
            default -> new Page(200, "<h1>受注一覧</h1>A0001 A0002");
        });
        app.start();
    }

    record Page(int status, String body) {}

    interface Handler { Page handle() throws InterruptedException; }

    static void page(String path, Handler handler) {
        app.createContext(path, exchange -> {
            try {
                if (!exchange.getRequestURI().getPath().equals(path)) return;
                Page page = handler.handle();
                byte[] bytes = page.body().getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(page.status(), bytes.length);
                exchange.getResponseBody().write(bytes);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                exchange.close();
            }
        });
    }

    static boolean portOpen() {
        try (Socket socket = new Socket()) {
            socket.connect(app.getAddress(), 1000);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    static int status(String path) {
        HttpResponse<String> response = get(path);
        return response == null ? 0 : response.statusCode();
    }

    static String body(String path) {
        HttpResponse<String> response = get(path);
        return response == null ? "" : response.body();
    }

    static HttpResponse<String> get(String path) {
        try {
            URI uri = URI.create("http://127.0.0.1:" + app.getAddress().getPort() + path);
            // 返事を待つ時間に限りを付ける。付けないと、監視のほうが固まる
            return client.send(HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(1)).build(),
                    HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            return null;
        }
    }
}
