package com.example.hash;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

public class HashDemo {
    public static void main(String[] args) throws Exception {
        boolean full = List.of(args).contains("full");

        // #region bcrypt
        PasswordEncoder bcrypt = new BCryptPasswordEncoder();
        String a = bcrypt.encode("sato-pass");
        String b = bcrypt.encode("sato-pass");
        System.out.println("# 同じパスワードを、2 回ハッシュにする");
        System.out.println("先頭: " + a.substring(0, 7) + "、長さ: " + a.length());
        System.out.println("2 つは同じ文字か: " + a.equals(b));
        System.out.println("どちらでも確かめられるか: " + bcrypt.matches("sato-pass", a) + ", " + bcrypt.matches("sato-pass", b));
        System.out.println("違うパスワード: " + bcrypt.matches("sato-pas", a));
        // #endregion bcrypt
        if (full) {
            System.out.println(a);
            System.out.println(b);
        }

        System.out.println("# SHA-256 だけだと、同じ人が分かる");
        System.out.println("佐藤: " + sha256("sato-pass").substring(0, 16) + "…");
        System.out.println("鈴木: " + sha256("sato-pass").substring(0, 16) + "…");

        // #region delegating
        PasswordEncoder encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        String old = "{SHA-256}" + sha256("sato-pass");   // 昔の方式で保存されていたもの
        System.out.println("# 方式の名前を、先頭に付けて保存する");
        System.out.println("新しく作ると: " + encoder.encode("sato-pass").substring(0, 15) + "…");
        System.out.println("昔のものも確かめられる: " + encoder.matches("sato-pass", old));
        System.out.println("作り直したほうがよいか: " + encoder.upgradeEncoding(old));
        // #endregion delegating

        System.out.println("# 72 バイトを超えるパスワード");
        try {
            bcrypt.encode("あ".repeat(25));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        if (full) {
            System.out.println("# 強さと、1 回にかかる時間");
            for (int strength : new int[] {8, 10, 12, 14}) {
                PasswordEncoder p = new BCryptPasswordEncoder(strength);
                p.encode("warm-up");
                long start = System.nanoTime();
                p.encode("sato-pass");
                System.out.printf("強さ %d: %d ミリ秒%n", strength, (System.nanoTime() - start) / 1_000_000);
            }
            long start = System.nanoTime();
            for (int i = 0; i < 1_000_000; i++) {
                sha256("password" + i);
            }
            System.out.printf("SHA-256 を 100 万回: %d ミリ秒%n", (System.nanoTime() - start) / 1_000_000);
        }
    }

    private static String sha256(String text) throws Exception {
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(hash);
    }
}
