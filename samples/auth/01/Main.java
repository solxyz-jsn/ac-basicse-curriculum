import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** ログインの状態を、サーバーが覚える方式と、利用者に持たせる方式 */
public class Main {
    static long now = 0;    // 分。時計の代わり

    // #region session
    /** セッション方式: 利用者には番号だけを渡し、中身はサーバーが覚える */
    static class SessionServer {
        final Map<String, String> sessions;

        SessionServer(Map<String, String> sessions) { this.sessions = sessions; }

        String login(String user) {
            String id = UUID.randomUUID().toString();
            sessions.put(id, user);
            return id;
        }

        String open(String id) {
            String user = sessions.get(id);
            return user == null ? "401 ログインしてください" : "200 " + user + " の画面";
        }

        void stop(String user) { sessions.values().removeIf(user::equals); }
    }
    // #endregion session

    // #region token
    /** トークン方式: 中身を利用者に渡し、サーバーは署名と期限だけを確かめる */
    static class TokenServer {
        static final String KEY = "server-side-secret-key-32-bytes!!";

        String login(String user, int minutes) throws Exception {
            String body = user + ":" + (now + minutes);
            return body + ":" + sign(body);
        }

        String open(String token) throws Exception {
            int cut = token.lastIndexOf(':');
            String body = token.substring(0, cut);
            if (!MessageDigest.isEqual(sign(body).getBytes(), token.substring(cut + 1).getBytes())) {
                return "401 署名が合わない";
            }
            String[] parts = body.split(":");
            if (now >= Long.parseLong(parts[1])) return "401 期限切れ";
            return "200 " + parts[0] + " の画面";
        }

        static String sign(String body) throws Exception {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(KEY.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(body.getBytes(StandardCharsets.UTF_8)));
        }
    }
    // #endregion token

    public static void main(String[] args) throws Exception {
        System.out.println("# 1 セッション方式。サーバーが 2 台で、別々に覚えている");
        var a = new SessionServer(new HashMap<>());
        var b = new SessionServer(new HashMap<>());
        String id = a.login("佐藤");
        System.out.println("A: " + a.open(id));
        System.out.println("B: " + b.open(id));

        System.out.println("# 2 セッション方式。覚える場所を、1 つにする");
        var shared = new HashMap<String, String>();
        a = new SessionServer(shared);
        b = new SessionServer(shared);
        id = a.login("佐藤");
        System.out.println("B: " + b.open(id));
        a.stop("佐藤");
        System.out.println("利用を止めた直後の B: " + b.open(id));

        System.out.println("# 3 トークン方式。どちらのサーバーも、何も覚えていない");
        var ta = new TokenServer();
        var tb = new TokenServer();
        String token = ta.login("佐藤", 30);
        System.out.println("B: " + tb.open(token));
        System.out.println("名前を書き換えると: " + tb.open(token.replace("佐藤", "社長")));
        System.out.println("利用を止めた直後の B: " + tb.open(token) + "(止めたことを、B は知らない)");
        now = 30;
        System.out.println("30 分後の B: " + tb.open(token));
    }
}
