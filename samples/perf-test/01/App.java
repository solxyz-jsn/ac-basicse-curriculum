import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/** 負荷をかけられる側。10 回に 1 回だけ遅く、20 回に 1 回は「200 なのに中身がエラー」を返す */
public class App {
    public static void main(String[] args) throws Exception {
        AtomicInteger count = new AtomicInteger();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 18098), 0);
        server.setExecutor(Executors.newFixedThreadPool(50));
        server.createContext("/orders", exchange -> {
            int n = count.incrementAndGet();
            try {
                Thread.sleep(n % 10 == 0 ? 600 : 50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            byte[] body = (n % 20 == 0 ? "ただいま混み合っています" : "受注一覧 A0001").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
    }
}
