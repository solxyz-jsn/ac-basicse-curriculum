import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** 漏れたハッシュから元のパスワードを探す。古い方式の移し方と、再設定のリンク */
public class Main {
    static final List<String> COMMON = List.of("123456", "password", "qwerty", "password123", "sakura", "summer2026");

    static String sha256(String s) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8)));
    }

    // #region slow
    /** 人ごとに違う値(salt)を混ぜ、わざと何度も計算する。標準の機能だけで使える方式 */
    static String slow(String password, byte[] salt, int count) throws Exception {
        var spec = new PBEKeySpec(password.toCharArray(), salt, count, 256);
        byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        return HexFormat.of().formatHex(hash);
    }
    // #endregion slow

    // #region wrap
    record Stored(String scheme, byte[] salt, String hash) {}

    /** 古い SHA-256 の値を、そのまま新しい方式で包む。元のパスワードは要らない */
    static Stored wrap(String oldHash, byte[] salt) throws Exception {
        return new Stored("sha256+slow", salt, slow(oldHash, salt, 100_000));
    }

    /** ログインできたときだけ、元のパスワードが手に入る。そのときに、新しい方式へ移す */
    static Stored login(Stored s, String password, byte[] newSalt) throws Exception {
        String input = s.scheme().equals("sha256+slow") ? sha256(password) : password;
        boolean ok = MessageDigest.isEqual(slow(input, s.salt(), 100_000).getBytes(), s.hash().getBytes());
        if (!ok) return null;
        return s.scheme().equals("slow") ? s : new Stored("slow", newSalt, slow(password, newSalt, 100_000));
    }
    // #endregion wrap

    // #region reset
    record Reset(String user, Instant until) {}

    static class ResetLinks {
        final Map<String, Reset> byHash = new HashMap<>();    // DB の代わり。元の値は保存しない

        String create(String user, Instant now) throws Exception {
            byte[] b = new byte[32];
            new SecureRandom().nextBytes(b);
            String token = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
            byHash.put(sha256(token), new Reset(user, now.plus(Duration.ofMinutes(30))));
            return token;                                     // メールで送る
        }

        String use(String token, Instant now) throws Exception {
            Reset r = byHash.remove(sha256(token));           // 1 回で消す
            if (r == null) return "使えないリンク";
            return now.isBefore(r.until()) ? r.user() + " の再設定画面" : "期限切れ";
        }
    }
    // #endregion reset

    public static void main(String[] args) throws Exception {
        System.out.println("# 1 SHA-256 だけで保存した表が、漏れた");
        var leaked = new LinkedHashMap<String, String>();
        leaked.put("佐藤", sha256("sakura"));
        leaked.put("鈴木", sha256("summer2026"));
        leaked.put("田中", sha256("sakura"));
        leaked.put("伊藤", sha256("kV8-tea-window-43"));
        var dictionary = new HashMap<String, String>();
        for (String p : COMMON) dictionary.put(sha256(p), p);    // 1 回作れば、全員に使える
        leaked.forEach((user, hash) ->
                System.out.println(user + "  " + hash.substring(0, 12) + "…  → " + dictionary.getOrDefault(hash, "(見つからない)")));

        System.out.println("# 2 人ごとに違う値を混ぜると、同じパスワードでも違う値になる");
        byte[] s1 = "salt-of-sato-001".getBytes(), s2 = "salt-of-tanaka-1".getBytes();
        System.out.println("佐藤  " + slow("sakura", s1, 100_000).substring(0, 12) + "…");
        System.out.println("田中  " + slow("sakura", s2, 100_000).substring(0, 12) + "…");

        System.out.println("# 3 古い方式からの移し方");
        Stored s = wrap(leaked.get("佐藤"), s1);
        System.out.println("夜のうちに、全員を包む: " + s.scheme());
        System.out.println("間違ったパスワード: " + (login(s, "qwerty", s2) == null ? "断る" : "通った"));
        System.out.println("正しいパスワード: " + login(s, "sakura", s2).scheme() + " に変わった");

        System.out.println("# 4 再設定のリンク");
        var links = new ResetLinks();
        Instant now = Instant.parse("2026-12-08T09:00:00Z");
        String token = links.create("佐藤", now);
        System.out.println("長さ: " + token.length() + " 文字");
        System.out.println("10 分後: " + links.use(token, now.plusSeconds(600)));
        System.out.println("もう一度: " + links.use(token, now.plusSeconds(700)));
        System.out.println("31 分後に使ったもの: " + links.use(links.create("佐藤", now), now.plusSeconds(1860)));

        if (args.length > 0) {
            for (int count : new int[] {1_000, 100_000, 600_000}) {
                long t = System.nanoTime();
                slow("sakura", s1, count);
                System.out.println(count + " 回: " + (System.nanoTime() - t) / 1_000_000 + " ミリ秒");
            }
        }
    }
}
