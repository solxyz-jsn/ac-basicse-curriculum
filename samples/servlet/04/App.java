import jakarta.servlet.Servlet;
import java.nio.file.Files;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

/** コンパイル済みの HelloServlet を、名前で探して Tomcat 11 に載せる */
public class App {
    public static void main(String[] args) throws Exception {
        Logger log = Logger.getLogger("org.apache");
        log.setLevel(Level.OFF);

        Servlet servlet;
        try {
            servlet = (Servlet) Class.forName("HelloServlet").getDeclaredConstructor().newInstance();
        } catch (NoClassDefFoundError | ClassCastException e) {
            System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage().replaceAll(" \\(.*", ""));
            return;
        }
        Tomcat tomcat = new Tomcat();
        tomcat.setBaseDir(Files.createTempDirectory("tomcat").toString());
        tomcat.setPort(Integer.parseInt(System.getenv().getOrDefault("PORT", "8080")));
        tomcat.getConnector();
        Context app = tomcat.addContext("", null);
        Tomcat.addServlet(app, "hello", servlet).addMapping("/hello");
        tomcat.start();
        System.out.println("起動しました");
        tomcat.getServer().await();
    }
}
