import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

public class App {
    record Order(String customer, int amount) {}

    /** 受注。DB の代わりで、すべての利用者に共通 */
    static final List<Order> ORDERS = new CopyOnWriteArrayList<>(List.of(
            new Order("青葉商事", 12000), new Order("港運輸<b>東</b>", 30000)));

    /** 練習用の利用者。本物のシステムでは、パスワードをこの形で持ってはいけない */
    static final Map<String, String> USERS = Map.of("aoba", "pass-a", "wakamatsu", "pass-w");

    static class LoginServlet extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
            html(response, """
                    <h1>ログイン</h1>
                    <form method="post" action="/login">
                      <label>利用者 <input name="user"></label>
                      <label>パスワード <input name="password" type="password"></label>
                      <button>ログイン</button>
                    </form>""");
        }

        // ここに doPost を書く
    }

    // ここに OrdersServlet、LogoutServlet、フィルタを書く

    static void html(HttpServletResponse response, String body) throws IOException {
        response.setContentType("text/html; charset=UTF-8");
        response.getWriter().println("<!DOCTYPE html><html lang=\"ja\"><title>受注</title><body>" + body + "</body></html>");
    }

    /** 利用者が入力した値を、HTML の中に文字として出すための変換 */
    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    public static void main(String[] args) throws Exception {
        Logger log = Logger.getLogger("org.apache");
        log.setLevel(Level.OFF);

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(Files.createTempDirectory("tomcat").toString());
        tomcat.setPort(Integer.parseInt(System.getenv().getOrDefault("PORT", "8080")));
        tomcat.getConnector();

        Context app = tomcat.addContext("", null);
        Tomcat.addServlet(app, "login", new LoginServlet()).addMapping("/login");

        tomcat.start();
        System.out.println("起動しました");
        tomcat.getServer().await();
    }
}
