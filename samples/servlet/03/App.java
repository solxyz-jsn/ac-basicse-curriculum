import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;

public class App {

    // #region filters
    /** すべてのリクエストの、始まりと終わりを記録する */
    static class AccessLogFilter implements Filter {
        @Override
        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
                throws IOException, ServletException {
            String uri = ((HttpServletRequest) request).getRequestURI();
            System.out.println("記録 開始 " + uri);
            try {
                chain.doFilter(request, response);  // 次のフィルタか、Servlet へ進む
            } finally {
                System.out.println("記録 終了 " + uri + " " + ((HttpServletResponse) response).getStatus());
            }
        }
    }

    /** ログインしていなければ、先へ進ませない */
    static class LoginCheckFilter implements Filter {
        @Override
        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
                throws IOException, ServletException {
            HttpServletRequest http = (HttpServletRequest) request;
            boolean loggedIn = http.getSession(false) != null && http.getSession(false).getAttribute("user") != null;
            System.out.println("  確認 ログイン済み=" + loggedIn);
            if (!loggedIn) {
                ((HttpServletResponse) response).sendRedirect("/login");
                return;  // chain.doFilter を呼ばない。Servlet は動かない
            }
            chain.doFilter(request, response);
        }
    }
    // #endregion filters

    /** 間違い: 次へ進むのも、返事を書くのも忘れた */
    static class ForgetfulFilter implements Filter {
        @Override
        public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) {
            System.out.println("  chain.doFilter を呼び忘れた");
        }
    }

    static class OrdersServlet extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
            System.out.println("    OrdersServlet");
            response.setContentType("text/plain; charset=UTF-8");
            response.getWriter().println("受注一覧");
        }
    }

    static class LoginServlet extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
            System.out.println("    LoginServlet");
            response.setContentType("text/plain; charset=UTF-8");
            response.getWriter().println("ログイン画面");
        }

        @Override
        protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
            request.getSession().setAttribute("user", request.getParameter("user"));
            request.changeSessionId();
            response.sendRedirect("/orders");
        }
    }

    static class BrokenServlet extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest request, HttpServletResponse response) {
            throw new IllegalStateException("在庫テーブルを読めません");
        }
    }

    public static void main(String[] args) throws Exception {
        Logger log = Logger.getLogger("org.apache");
        log.setLevel(Level.OFF);

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(Files.createTempDirectory("tomcat").toString());
        tomcat.setPort(Integer.parseInt(System.getenv().getOrDefault("PORT", "8080")));
        tomcat.getConnector();

        Context app = tomcat.addContext("", null);
        add(app, "/orders", new OrdersServlet());
        add(app, "/login", new LoginServlet());
        add(app, "/broken", new BrokenServlet());
        add(app, "/forgot", new OrdersServlet());
        // #region order
        filter(app, "/*", new AccessLogFilter());        // 1 番目
        filter(app, "/orders", new LoginCheckFilter());  // 2 番目
        // #endregion order
        filter(app, "/forgot", new ForgetfulFilter());

        tomcat.start();
        System.out.println("起動しました");
        tomcat.getServer().await();
    }

    static void add(Context app, String url, HttpServlet servlet) {
        String name = servlet.getClass().getSimpleName() + url;
        Tomcat.addServlet(app, name, servlet).addMapping(url);
    }

    /** 登録した順に動く */
    static void filter(Context app, String url, Filter filter) {
        FilterDef def = new FilterDef();
        def.setFilterName(filter.getClass().getSimpleName());
        def.setFilter(filter);
        app.addFilterDef(def);
        FilterMap map = new FilterMap();
        map.setFilterName(def.getFilterName());
        map.addURLPattern(url);
        app.addFilterMap(map);
    }
}
