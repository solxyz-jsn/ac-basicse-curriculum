import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/** 仕様書と少しずつずれた、受注 API。どれも、画面で見ただけでは気づきにくい */
public class App {
    public static void main(String[] args) throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 18097), 0);
        // #region drift
        server.createContext("/orders", ex -> {
            String path = ex.getRequestURI().getPath();
            int status = 200;
            String body;
            if (ex.getRequestMethod().equals("POST")) {
                body = """
                        {"orderNo":"A005","customer":"青葉商事","orderedOn":"2026-12-20","amount":5000,"status":"RECEIVED"}""";
            } else if (path.equals("/orders")) {
                body = """
                        [{"orderNo":"A001","customer":"青葉商事","orderedOn":"2026/12/01","amount":12000,"status":"RECEIVED"},
                         {"orderNo":"A002","customer":"若松工業","orderedOn":"2026/12/03","amount":80000,"status":"HOLD"}]""";
            } else if (path.equals("/orders/A001")) {
                body = """
                        {"orderNo":"A001","customer":"青葉商事","orderedOn":"2026-12-01","amount":12000,"status":"RECEIVED","memo":"値引きの交渉中"}""";
            } else {
                status = 404;
                body = """
                        {"message":"not found"}""";
            }
            // #endregion drift
            try (ex) {
                byte[] b = body.getBytes(StandardCharsets.UTF_8);
                ex.getResponseHeaders().set("Content-Type", status == 200 ? "application/json" : "application/problem+json");
                ex.sendResponseHeaders(status, b.length);
                ex.getResponseBody().write(b);
            }
        });
        server.start();
        System.out.println("起動した");
    }
}
