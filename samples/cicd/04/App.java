import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** 配られるアプリの代わり。自分の版を答える。/health は、使える状態かを答える */
public class App {
    public static void main(String[] args) throws Exception {
        String version = Files.readString(Path.of(args[0], "VERSION")).strip();
        boolean healthy = !Files.exists(Path.of(args[0], "BROKEN"));
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", Integer.parseInt(args[1])), 0);
        server.createContext("/", ex -> {
            try (ex) {
                boolean health = ex.getRequestURI().getPath().equals("/health");
                byte[] b = (health ? (healthy ? "OK" : "DB につながらない") : "版 " + version).getBytes(StandardCharsets.UTF_8);
                ex.sendResponseHeaders(health && !healthy ? 503 : 200, b.length);
                ex.getResponseBody().write(b);
            }
        });
        server.start();
    }
}
