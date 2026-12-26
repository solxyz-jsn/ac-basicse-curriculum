import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** JWT を作り、中を見て、書き換えて、確かめる。標準の機能だけで、仕組みを見る(本番ではライブラリーを使う) */
public class Main {
    static final long NOW = 1_765_500_000L;    // 確かめる時刻(1970 年からの秒)

    static String b64(byte[] b) { return Base64.getUrlEncoder().withoutPadding().encodeToString(b); }
    static String b64(String s) { return b64(s.getBytes(StandardCharsets.UTF_8)); }
    static String text(String b64) { return new String(Base64.getUrlDecoder().decode(b64), StandardCharsets.UTF_8); }

    // #region create
    static String create(String header, String payload, KeyPair keys) throws Exception {
        String body = b64(header) + "." + b64(payload);
        Signature s = Signature.getInstance("SHA256withRSA");
        s.initSign(keys.getPrivate());               // 作れるのは、秘密鍵を持つ認証サーバーだけ
        s.update(body.getBytes(StandardCharsets.US_ASCII));
        return body + "." + b64(s.sign());
    }
    // #endregion create

    // #region verify
    static String verify(String jwt, PublicKey key) throws Exception {
        String[] p = jwt.split("\\.", -1);
        // 1 方式は、こちらで決める。トークンに書いてあるものを信じない
        if (!"RS256".equals(value(text(p[0]), "alg"))) return "断る: 方式が RS256 ではない";
        // 2 署名
        Signature s = Signature.getInstance("SHA256withRSA");
        s.initVerify(key);
        s.update((p[0] + "." + p[1]).getBytes(StandardCharsets.US_ASCII));
        if (!s.verify(Base64.getUrlDecoder().decode(p[2]))) return "断る: 署名が合わない";
        // 3 だれが作り、だれに宛て、いつまでか
        String claims = text(p[1]);
        if (!"https://login.example.com".equals(value(claims, "iss"))) return "断る: 作った人が違う";
        if (!"orders-api".equals(value(claims, "aud"))) return "断る: ほかのシステム宛て";
        if (NOW >= Long.parseLong(value(claims, "exp"))) return "断る: 期限切れ";
        return "受け付ける: " + value(claims, "sub");
    }
    // #endregion verify

    /** 見本のための、簡単な読み取り。"名前":値 だけを扱う */
    static String value(String json, String name) {
        Matcher m = Pattern.compile("\"" + name + "\":\"?([^\",}]*)").matcher(json);
        return m.find() ? m.group(1) : "0";
    }

    static String claims(String sub, String aud, long exp) {
        return "{\"iss\":\"https://login.example.com\",\"sub\":\"" + sub + "\",\"aud\":\"" + aud + "\",\"exp\":" + exp + "}";
    }

    public static void main(String[] args) throws Exception {
        var generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair server = generator.generateKeyPair();
        KeyPair attacker = generator.generateKeyPair();
        String header = "{\"alg\":\"RS256\",\"typ\":\"JWT\"}";

        String jwt = create(header, claims("sato", "orders-api", NOW + 600), server);
        String[] p = jwt.split("\\.");
        System.out.println("# 鍵がなくても、中は読める");
        System.out.println(p[0] + " → " + text(p[0]));
        System.out.println(p[1].substring(0, 36) + "… → " + text(p[1]));

        System.out.println("# 確かめる");
        System.out.println("正しいもの          " + verify(jwt, server.getPublic()));
        System.out.println("名前を書き換えた    "
                + verify(p[0] + "." + b64(claims("shacho", "orders-api", NOW + 600)) + "." + p[2], server.getPublic()));
        System.out.println("攻撃者の鍵で作った  "
                + verify(create(header, claims("shacho", "orders-api", NOW + 600), attacker), server.getPublic()));
        System.out.println("方式を none にした  "
                + verify(b64("{\"alg\":\"none\"}") + "." + b64(claims("shacho", "orders-api", NOW + 600)) + ".", server.getPublic()));
        System.out.println("別のシステム宛て    "
                + verify(create(header, claims("sato", "mail-api", NOW + 600), server), server.getPublic()));
        System.out.println("期限が過ぎた        "
                + verify(create(header, claims("sato", "orders-api", NOW - 1), server), server.getPublic()));
    }
}
