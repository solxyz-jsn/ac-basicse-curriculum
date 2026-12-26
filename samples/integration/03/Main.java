import com.sun.net.httpserver.HttpServer;
import java.io.StringReader;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

/** 同じ在庫の問い合わせを、REST と SOAP で呼ぶ。相手のシステムも、このプログラムの中で動かす */
public class Main {
    static final String SOAP = "http://schemas.xmlsoap.org/soap/envelope/";
    static final String STOCK = "http://example.com/stock";

    // #region soap
    static String envelope(String code) {
        return """
                <soapenv:Envelope xmlns:soapenv="%s" xmlns:st="%s">
                  <soapenv:Body>
                    <st:GetStock><st:Code>%s</st:Code></st:GetStock>
                  </soapenv:Body>
                </soapenv:Envelope>""".formatted(SOAP, STOCK, code);
    }

    /** 名前空間(URL の形の名前)と、要素の名前の組で探す。頭に付く ns2: などは、相手が自由に変えられる */
    static String read(String xml, String ns, String name) throws Exception {
        var f = DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);
        f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        Element root = f.newDocumentBuilder().parse(new InputSource(new StringReader(xml))).getDocumentElement();
        var list = root.getElementsByTagNameNS(ns, name);
        return list.getLength() == 0 ? null : list.item(0).getTextContent();
    }

    static String soapStock(HttpClient http, String base, String code) throws Exception {
        var res = http.send(HttpRequest.newBuilder(URI.create(base + "/soap"))
                .timeout(Duration.ofMillis(500))
                .header("Content-Type", "text/xml; charset=UTF-8")
                .header("SOAPAction", "\"http://example.com/stock/GetStock\"")
                .POST(HttpRequest.BodyPublishers.ofString(envelope(code))).build(), HttpResponse.BodyHandlers.ofString());
        // SOAP 1.1 では、エラーも XML で返る。faultstring には名前空間が付かないので、文字の並びで探す
        if (res.statusCode() == 500) return "Fault: " + res.body().replaceAll("(?s).*<faultstring>(.*?)</faultstring>.*", "$1");
        return read(res.body(), STOCK, "Quantity") + " 個";
    }
    // #endregion soap

    // #region rest
    static String restStock(HttpClient http, String base, String code) throws Exception {
        try {
            var res = http.send(HttpRequest.newBuilder(URI.create(base + "/stocks/" + code))
                    .timeout(Duration.ofMillis(500)).build(), HttpResponse.BodyHandlers.ofString());
            return res.statusCode() + " " + res.body();
        } catch (HttpTimeoutException e) {
            return "時間切れ。相手が受け付けたかどうかは、分からない";
        }
    }
    // #endregion rest

    static HttpServer start() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.createContext("/", ex -> {
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String path = ex.getRequestURI().getPath();
            int status = 200;
            String out;
            if (path.equals("/soap")) {
                if (body.contains("P999")) {
                    status = 500;
                    out = "<S:Envelope xmlns:S=\"" + SOAP + "\"><S:Body><S:Fault><faultcode>S:Client</faultcode>"
                            + "<faultstring>商品がありません</faultstring></S:Fault></S:Body></S:Envelope>";
                } else {
                    // P002 を扱うサーバーだけ、版が新しく、頭の文字が違う
                    String p = body.contains("P002") ? "ns3" : "ns2";
                    out = "<S:Envelope xmlns:S=\"" + SOAP + "\"><S:Body><" + p + ":GetStockResponse xmlns:" + p + "=\"" + STOCK
                            + "\"><" + p + ":Quantity>10</" + p + ":Quantity></" + p + ":GetStockResponse></S:Body></S:Envelope>";
                }
            } else if (path.endsWith("P999")) {
                status = 404;
                out = "{\"message\":\"商品がありません\"}";
            } else {
                if (path.endsWith("P-slow")) sleep(1_500);
                out = "{\"code\":\"P001\",\"quantity\":10}";
            }
            byte[] b = out.getBytes(StandardCharsets.UTF_8);
            try (ex) {
                ex.sendResponseHeaders(status, b.length);
                ex.getResponseBody().write(b);
            } catch (java.io.IOException e) {
                // 呼んだ側が、待たずに切った
            }
        });
        server.start();
        return server;
    }

    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    public static void main(String[] args) throws Exception {
        var server = start();
        String base = "http://127.0.0.1:" + server.getAddress().getPort();
        var http = HttpClient.newBuilder().connectTimeout(Duration.ofMillis(500)).build();

        System.out.println("# REST");
        System.out.println("GET /stocks/P001  → " + restStock(http, base, "P001"));
        System.out.println("GET /stocks/P999  → " + restStock(http, base, "P999"));
        System.out.println("GET /stocks/P-slow → " + restStock(http, base, "P-slow"));

        System.out.println("# SOAP で送るもの");
        System.out.println(envelope("P001"));
        System.out.println("P001 → " + soapStock(http, base, "P001"));
        System.out.println("P002 → " + soapStock(http, base, "P002") + "(返事の頭の文字が ns3 に変わっていた)");
        System.out.println("P999 → " + soapStock(http, base, "P999"));
        System.exit(0);
    }
}
