import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;

public class App {
    record Order(String customer, int amount) {}

    static final List<Order> ORDERS = new CopyOnWriteArrayList<>(List.of(
            new Order("青葉商事", 12000), new Order("港運輸<b>東</b>", 30000)));

    static final Map<String, String> USERS = Map.of("aoba", "pass-a", "wakamatsu", "pass-w");

    static class LoginServlet extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
            show(response, "");
        }

        @Override
        protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
            request.setCharacterEncoding("UTF-8");
            String user = request.getParameter("user");
            String password = request.getParameter("password");
            if (user == null || password == null || !password.equals(USERS.get(user))) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                show(response, "<p role=\"alert\">利用者またはパスワードが違います</p>");
                return;
            }
            HttpSession session = request.getSession();
            request.changeSessionId();
            session.setAttribute("user", user);
            response.sendRedirect("/orders");
        }

        private void show(HttpServletResponse response, String message) throws IOException {
            html(response, "<h1>ログイン</h1>" + message + """
                    <form method="post" action="/login">
                      <label>利用者 <input name="user"></label>
                      <label>パスワード <input name="password" type="password"></label>
                      <button>ログイン</button>
                    </form>""");
        }
    }

    static class OrdersServlet extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
            show(request, response, "", "", "");
        }

        @Override
        protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
            request.setCharacterEncoding("UTF-8");
            String customer = text(request, "customer");
            String amount = text(request, "amount");
            if (customer.isBlank() || !amount.matches("[1-9][0-9]{0,8}")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                show(request, response, "<p role=\"alert\">得意先と、1 以上の整数の金額を入力してください</p>", customer, amount);
                return;
            }
            ORDERS.add(new Order(customer, Integer.parseInt(amount)));
            response.sendRedirect("/orders");  // 再読み込みしても、もう一度登録されない
        }

        private static String text(HttpServletRequest request, String name) {
            String value = request.getParameter(name);
            return value == null ? "" : value;
        }

        private void show(HttpServletRequest request, HttpServletResponse response,
                String message, String customer, String amount) throws IOException {
            StringBuilder body = new StringBuilder();
            body.append("<h1>受注一覧</h1><p>").append(escape((String) request.getSession().getAttribute("user"))).append(" さん</p>");
            body.append(message).append("<ul>");
            for (Order order : ORDERS) {
                body.append("<li>").append(escape(order.customer())).append(" ").append("%,d 円".formatted(order.amount())).append("</li>");
            }
            body.append("</ul>").append("""
                    <form method="post" action="/orders">
                      <label>得意先 <input name="customer" value="%s"></label>
                      <label>金額 <input name="amount" value="%s"></label>
                      <button>登録</button>
                    </form>
                    <form method="post" action="/logout"><button>ログアウト</button></form>""".formatted(escape(customer), escape(amount)));
            html(response, body.toString());
        }
    }

    static class LogoutServlet extends HttpServlet {
        @Override
        protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect("/login");
        }
    }

    /** ログイン画面のほかは、すべてログインを求める。画面を足したときに、確認を忘れないため */
    static class LoginCheckFilter implements Filter {
        @Override
        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
                throws IOException, ServletException {
            HttpServletRequest http = (HttpServletRequest) request;
            HttpSession session = http.getSession(false);
            boolean loggedIn = session != null && session.getAttribute("user") != null;
            if (!loggedIn && !"/login".equals(http.getServletPath())) {
                ((HttpServletResponse) response).sendRedirect("/login");
                return;
            }
            chain.doFilter(request, response);
        }
    }

    static void html(HttpServletResponse response, String body) throws IOException {
        response.setContentType("text/html; charset=UTF-8");
        response.getWriter().println("<!DOCTYPE html><html lang=\"ja\"><title>受注</title><body>" + body + "</body></html>");
    }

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
        Tomcat.addServlet(app, "orders", new OrdersServlet()).addMapping("/orders");
        Tomcat.addServlet(app, "logout", new LogoutServlet()).addMapping("/logout");

        FilterDef def = new FilterDef();
        def.setFilterName("loginCheck");
        def.setFilter(new LoginCheckFilter());
        app.addFilterDef(def);
        FilterMap map = new FilterMap();
        map.setFilterName("loginCheck");
        map.addURLPattern("/*");
        app.addFilterMap(map);

        tomcat.start();
        System.out.println("起動しました");
        tomcat.getServer().await();
    }
}
