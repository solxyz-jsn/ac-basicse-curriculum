import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class OrderServlet extends HttpServlet {
    @Override
    public void init() throws ServletException {
        // 起動のときに、必要な設定を確かめる
        if (getServletContext().getInitParameter("office") == null) {
            throw new ServletException("web.xml に office がない");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        if (req.getParameter("ms") != null) {
            try { Thread.sleep(Long.parseLong(req.getParameter("ms"))); } catch (InterruptedException e) { return; }
        }
        res.setContentType("text/plain; charset=UTF-8");
        res.getWriter().println("注文の一覧(アプリの入口は「" + req.getContextPath() + "」)");
    }
}
