import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.util.TimeZone;
import java.util.stream.Stream;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;

/** 社内の認証局と 4 種類のサーバー証明書を作り、https で接続した結果を比べる */
public class Main {
    static final char[] PASS = "changeit".toCharArray();
    static Path dir;

    public static void main(String[] args) throws Exception {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"));
        dir = Files.createTempDirectory("tls");
        try {
            // 認証局(CA)を 2 つ作る。クライアントが信頼するのは internal-ca だけ
            createCa("internal-ca");
            createCa("unknown-ca");
            keytool("-importcert", "-noprompt", "-alias", "ca", "-file", file("internal-ca.crt"),
                    "-keystore", file("trust.p12"), "-storepass", "changeit");

            // #region cases
            connect("正しい証明書", "internal-ca", "dns:localhost", "-1d", "365");
            connect("期限切れ", "internal-ca", "dns:localhost", "2025/01/01 00:00:00", "90");
            connect("名前の違い", "internal-ca", "dns:order.example.com", "-1d", "365");
            connect("知らない認証局", "unknown-ca", "dns:localhost", "-1d", "365");
            // #endregion cases
        } finally {
            try (Stream<Path> files = Files.list(dir)) {
                for (Path f : files.toList()) Files.delete(f);
            }
            Files.delete(dir);
        }
    }

    static void createCa(String ca) throws Exception {
        keytool("-genkeypair", "-alias", "ca", "-keyalg", "RSA", "-dname", "CN=" + ca, "-ext", "bc:c",
                "-validity", "3650", "-keystore", file(ca + ".p12"), "-storepass", "changeit");
        keytool("-exportcert", "-rfc", "-alias", "ca", "-file", file(ca + ".crt"),
                "-keystore", file(ca + ".p12"), "-storepass", "changeit");
    }

    static void connect(String title, String ca, String san, String start, String days) throws Exception {
        // サーバーの鍵を作り、認証局に署名してもらった証明書を組み込む
        String server = file("server.p12");
        Files.deleteIfExists(Path.of(server));
        keytool("-genkeypair", "-alias", "server", "-keyalg", "RSA", "-dname", "CN=server",
                "-keystore", server, "-storepass", "changeit");
        keytool("-certreq", "-alias", "server", "-file", file("server.csr"), "-keystore", server, "-storepass", "changeit");
        keytool("-gencert", "-alias", "ca", "-infile", file("server.csr"), "-outfile", file("server.crt"), "-rfc",
                "-ext", "san=" + san, "-startdate", start, "-validity", days,
                "-keystore", file(ca + ".p12"), "-storepass", "changeit");
        keytool("-importcert", "-noprompt", "-alias", "ca", "-file", file(ca + ".crt"), "-keystore", server, "-storepass", "changeit");
        keytool("-importcert", "-noprompt", "-alias", "server", "-file", file("server.crt"), "-keystore", server, "-storepass", "changeit");

        HttpsServer web = HttpsServer.create(new InetSocketAddress("localhost", 0), 0);
        web.setHttpsConfigurator(new HttpsConfigurator(serverContext(server)));
        web.createContext("/", exchange -> {
            exchange.sendResponseHeaders(200, -1);
            exchange.close();
        });
        web.start();
        try (HttpClient client = HttpClient.newBuilder().sslContext(clientContext()).build()) {
            URI uri = URI.create("https://localhost:" + web.getAddress().getPort() + "/");
            int status = client.send(HttpRequest.newBuilder(uri).build(), BodyHandlers.discarding()).statusCode();
            System.out.println(title + ": " + status);
        } catch (IOException e) {
            // JDK の版によって、先頭に (certificate_expired) のような種類が付く。どの版でも同じ表示にする
            System.out.println(title + ": " + e.getMessage().replaceFirst("^\\([a-z_]+\\) ", ""));
        } finally {
            web.stop(0);
        }
    }

    static SSLContext serverContext(String file) throws Exception {
        KeyManagerFactory keys = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        keys.init(KeyStore.getInstance(Path.of(file).toFile(), PASS), PASS);
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(keys.getKeyManagers(), null, null);
        return context;
    }

    static SSLContext clientContext() throws Exception {
        TrustManagerFactory trust = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        trust.init(KeyStore.getInstance(Path.of(file("trust.p12")).toFile(), PASS));
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, trust.getTrustManagers(), null);
        return context;
    }

    static String file(String name) {
        return dir.resolve(name).toString();
    }

    static void keytool(String... args) throws Exception {
        String[] command = Stream.concat(
                Stream.of(Path.of(System.getProperty("java.home"), "bin", "keytool").toString()), Stream.of(args)).toArray(String[]::new);
        Process p = new ProcessBuilder(command).redirectErrorStream(true).start();
        String output = new String(p.getInputStream().readAllBytes());
        if (p.waitFor() != 0) throw new IllegalStateException(String.join(" ", command) + "\n" + output);
    }
}
