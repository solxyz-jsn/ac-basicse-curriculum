import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import javax.naming.InitialContext;
import javax.naming.NamingException;

public class WhichServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        res.setContentType("text/plain; charset=UTF-8");
        String office;
        try {
            // 名前だけで頼む。中身は、サーバーの側の設定で決まる
            office = (String) new InitialContext().lookup("java:comp/env/office");
        } catch (NamingException e) {
            office = "見つからない(" + e.getMessage() + ")";
        }
        res.getWriter().println("部品 Ver: " + Ver.get() + "\n設定 office: " + office);
    }
}
