import java.security.MessageDigest;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/** 認可コードのやり取りを、1 つのプログラムの中でまねる。通信はしない */
public class Main {
    // #region server
    /** 認可サーバー。引換券(コード)を配り、トークンと引き換える */
    static class AuthServer {
        record Ticket(String user, String redirect, String challenge) {}
        final Map<String, Ticket> tickets = new HashMap<>();
        int count = 0;

        /** ブラウザーから。ログインが済んだら、引換券を、登録してある戻り先へ渡す */
        String authorize(String user, String redirect, String challenge) {
            if (!redirect.equals("https://app.example.com/callback")) return "断る: 登録のない戻り先";
            String code = "code-" + ++count;
            tickets.put(code, new Ticket(user, redirect, challenge));
            return code;
        }

        /** アプリのサーバーから。引換券は 1 回だけ使える */
        String token(String code, String verifier) throws Exception {
            Ticket t = tickets.remove(code);
            if (t == null) return "断る: 使い終わったか、知らない引換券";
            if (!challenge(verifier).equals(t.challenge())) return "断る: 合言葉の元が違う";
            return t.user() + " のトークン";
        }
    }
    // #endregion server

    // #region pkce
    /** 合言葉の元(verifier)から、見られてもよい形(challenge)を作る。逆には戻せない */
    static String challenge(String verifier) throws Exception {
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(verifier.getBytes("US-ASCII"));
        return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
    }
    // #endregion pkce

    // #region state
    /** アプリ。戻ってきたものが、自分が始めたログインの続きかを確かめる */
    static String callback(String myState, String returnedState) {
        return myState.equals(returnedState) ? "続ける" : "断る: 自分が始めたログインではない";
    }
    // #endregion state

    public static void main(String[] args) throws Exception {
        String app = "https://app.example.com/callback";
        // RFC 7636 の付録 B に載っている、確かめるための値
        String verifier = "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk";
        System.out.println("# 合言葉");
        System.out.println("challenge = " + challenge(verifier));

        var server = new AuthServer();
        System.out.println("# 正しい流れ");
        String code = server.authorize("佐藤", app, challenge(verifier));
        System.out.println("引換券: " + code);
        System.out.println("引き換え: " + server.token(code, verifier));
        System.out.println("同じ引換券で、もう一度: " + server.token(code, verifier));

        System.out.println("# 引換券を盗まれた");
        code = server.authorize("佐藤", app, challenge(verifier));
        System.out.println("盗んだ人: " + server.token(code, "guess"));

        System.out.println("# 戻り先を、偽のサイトにされた");
        System.out.println(server.authorize("佐藤", "https://evil.example.net/callback", challenge(verifier)));

        System.out.println("# 攻撃者の引換券が付いた URL を、踏まされた");
        System.out.println(callback("state-of-sato", "state-of-attacker"));
    }
}
