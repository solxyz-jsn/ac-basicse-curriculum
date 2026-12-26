import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

public class App {

    /** いつ、何回呼ばれるかを記録する */
    static class HelloServlet extends HttpServlet {
        HelloServlet() {
            System.out.println("new HelloServlet");
        }

        @Override
        public void init() {
            System.out.println("init");
        }

        @Override
        protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
            System.out.println("doGet " + request.getRequestURI());
            String name = request.getParameter("name");
            response.setContentType("text/plain; charset=UTF-8");
            response.getWriter().println("こんにちは、" + (name == null ? "ゲスト" : name) + "さん");
        }

        @Override
        public void destroy() {
            System.out.println("destroy");
        }
    }

    /** 登録を受け付ける。doGet は書いていない */
    static class OrderServlet extends HttpServlet {
        @Override
        protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
            request.setCharacterEncoding("UTF-8");
            String customer = request.getParameter("customer");
            response.setContentType("text/plain; charset=UTF-8");
            if (customer == null || customer.isBlank()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().println("得意先を入力してください");
                return;
            }
            System.out.println("登録 " + customer);
            response.sendRedirect("/hello?name=order");
        }
    }

    /** 処理の途中で例外が出た場合 */
    static class BrokenServlet extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest request, HttpServletResponse response) {
            throw new IllegalStateException("在庫テーブルを読めません");
        }
    }

    // #region race
    /** 悪い例: 利用者ごとの値を、フィールドに置く */
    static class FieldServlet extends HttpServlet {
        private String name;

        @Override
        protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
            name = request.getParameter("name");
            slowWork();
            response.setContentType("text/plain; charset=UTF-8");
            response.getWriter().println(name + " さんの受注一覧");
        }
    }

    /** 良い例: メソッドの中の変数に置く */
    static class LocalServlet extends HttpServlet {
        @Override
        protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
            String name = request.getParameter("name");
            slowWork();
            response.setContentType("text/plain; charset=UTF-8");
            response.getWriter().println(name + " さんの受注一覧");
        }
    }
    // #endregion race

    /** DB の検索などで待つ時間の代わり */
    static void slowWork() {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws Exception {
        Logger log = Logger.getLogger("org.apache");
        log.setLevel(Level.OFF);  // 出力を見やすくするため。仕事では消さない

        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(Files.createTempDirectory("tomcat").toString());
        tomcat.setPort(Integer.parseInt(System.getenv().getOrDefault("PORT", "8080")));
        tomcat.getConnector();

        Context app = tomcat.addContext("", null);
        add(app, "/hello", new HelloServlet());
        add(app, "/orders", new OrderServlet());
        add(app, "/broken", new BrokenServlet());
        add(app, "/field", new FieldServlet());
        add(app, "/local", new LocalServlet());

        tomcat.start();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                tomcat.stop();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }));
        System.out.println("起動しました");
        tomcat.getServer().await();
    }

    /** URL と Servlet を結び付ける */
    static void add(Context app, String url, HttpServlet servlet) {
        String name = servlet.getClass().getSimpleName();
        Tomcat.addServlet(app, name, servlet).addMapping(url);
    }
}
