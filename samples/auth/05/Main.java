import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.util.HashSet;
import java.util.Set;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** ワンタイムパスワード(TOTP)と、パスキーの考え方 */
public class Main {
    // #region totp
    /** 秘密の値と、今の時刻(30 秒ごとの番号)から、数字を作る */
    static String totp(byte[] secret, long seconds, int digits) throws Exception {
        long step = seconds / 30;
        Mac mac = Mac.getInstance("HmacSHA1");
        mac.init(new SecretKeySpec(secret, "HmacSHA1"));
        byte[] h = mac.doFinal(ByteBuffer.allocate(8).putLong(step).array());
        int at = h[h.length - 1] & 0x0f;                       // 取り出す場所も、計算で決まる
        int n = ByteBuffer.wrap(h, at, 4).getInt() & 0x7fffffff;
        return String.format("%0" + digits + "d", n % (int) Math.pow(10, digits));
    }
    // #endregion totp

    // #region check
    static final Set<Long> used = new HashSet<>();

    /** 時計のずれを、前後 1 つ(30 秒)まで許す。使った番号は、もう受け付けない */
    static String check(byte[] secret, String code, long now) throws Exception {
        for (long step = now / 30 - 1; step <= now / 30 + 1; step++) {
            if (totp(secret, step * 30, 6).equals(code)) {
                return used.add(step) ? "受け付ける" : "断る: 一度使ったもの";
            }
        }
        return "断る: 合わない";
    }
    // #endregion check

    // #region passkey
    /** 端末は、ブラウザーが今開いているサイトの名前を混ぜて署名する */
    static byte[] sign(KeyPair device, String challenge, String origin) throws Exception {
        Signature s = Signature.getInstance("SHA256withECDSA");
        s.initSign(device.getPrivate());
        s.update((challenge + "|" + origin).getBytes(StandardCharsets.UTF_8));
        return s.sign();
    }

    /** サーバーは、自分のサイトの名前で確かめる */
    static boolean verify(KeyPair device, String challenge, byte[] signature) throws Exception {
        Signature s = Signature.getInstance("SHA256withECDSA");
        s.initVerify(device.getPublic());
        s.update((challenge + "|https://bank.example.com").getBytes(StandardCharsets.UTF_8));
        return s.verify(signature);
    }
    // #endregion passkey

    public static void main(String[] args) throws Exception {
        byte[] secret = "12345678901234567890".getBytes(StandardCharsets.US_ASCII);

        System.out.println("# RFC 6238 の付録 B にある値と比べる(8 桁)");
        for (long t : new long[] {59, 1111111109, 1111111111, 1234567890}) {
            System.out.println(t + " 秒  " + totp(secret, t, 8));
        }

        long now = 1_765_184_400L;
        System.out.println("# 6 桁で使う");
        String code = totp(secret, now, 6);
        System.out.println("今の番号             " + check(secret, code, now));
        System.out.println("同じ番号をもう一度   " + check(secret, code, now + 5));
        System.out.println("時計が 30 秒遅れた端末 " + check(secret, totp(secret, now + 60, 6), now + 90));
        System.out.println("5 分前の番号         " + check(secret, totp(secret, now + 300, 6), now + 600));

        System.out.println("# 偽のサイトが、入力をそのまま本物に送る");
        String typed = totp(secret, now + 900, 6);
        System.out.println("6 桁の番号: " + check(secret, typed, now + 903));

        var generator = KeyPairGenerator.getInstance("EC");
        generator.initialize(256);
        KeyPair device = generator.generateKeyPair();
        System.out.println("# パスキー");
        System.out.println("本物のサイトで: " + (verify(device, "c-1", sign(device, "c-1", "https://bank.example.com")) ? "受け付ける" : "断る"));
        System.out.println("偽のサイトが中継: " + (verify(device, "c-2", sign(device, "c-2", "https://bank-example.net")) ? "受け付ける" : "断る"));
    }
}
