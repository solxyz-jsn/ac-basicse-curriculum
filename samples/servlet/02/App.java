import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.file.Files;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.http.Rfc6265CookieProcessor;

public class App {

    /** ログイン。パスワードの確認は省いている(Spring Security のカリキュラムで扱う) */
    static class LoginServlet extends HttpServlet {
        @Override
        protected void doPost(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
            HttpSession session = request.getSession();  // なければ作る
            request.changeSessionId();                   // ログインの前後で、セッション ID を変える
            session.setAttribute("user", request.getParameter("user"));
            write(response, "ログインしました");
        }
    }

    /** だれがログインしているか */
    static class MeServlet extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
            HttpSession session = request.getSession(false);  // なければ null。勝手に作らない
            if (session == null || session.getAttribute("user") == null) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                write(response, "ログインしていません");
                return;
            }
            write(response, session.getAttribute("user") + " さん");
        }
    }

    /** 検索条件を、セッションに置く悪い例と、リクエストで渡す良い例 */
    static class SearchServlet extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
            HttpSession session = request.getSession();
            String customer = request.getParameter("customer");
            if (customer != null) {
                session.setAttribute("customer", customer);
            }
            if ("csv".equals(request.getParameter("output"))) {
                write(response, "CSV: " + session.getAttribute("customer") + " の受注");
            } else {
                write(response, "一覧: " + customer + " の受注");
            }
        }
    }

    static class LogoutServlet extends HttpServlet {
        @Override
        protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            write(response, "ログアウトしました");
        }
    }

    static void write(HttpServletResponse response, String text) throws IOException {
        response.setContentType("text/plain; charset=UTF-8");
        response.getWriter().println(text);
    }

    public static void main(String[] args) throws Exception {
        Logger log = Logger.getLogger("org.apache");
        log.setLevel(Level.OFF);

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(Files.createTempDirectory("tomcat").toString());
        tomcat.setPort(Integer.parseInt(System.getenv().getOrDefault("PORT", "8080")));
        tomcat.getConnector();

        Context app = tomcat.addContext("", null);
        app.setSessionTimeout(30);  // 分。最後のアクセスから数える
        Rfc6265CookieProcessor cookies = new Rfc6265CookieProcessor();
        cookies.setSameSiteCookies("lax");
        app.setCookieProcessor(cookies);
        add(app, "/login", new LoginServlet());
        add(app, "/me", new MeServlet());
        add(app, "/search", new SearchServlet());
        add(app, "/logout", new LogoutServlet());

        tomcat.start();
        System.out.println("起動しました");
        tomcat.getServer().await();
    }

    static void add(Context app, String url, HttpServlet servlet) {
        String name = servlet.getClass().getSimpleName();
        Tomcat.addServlet(app, name, servlet).addMapping(url);
    }
}
