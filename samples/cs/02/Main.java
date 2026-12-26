import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.List;

public class Main {
    static final Charset UTF_8 = StandardCharsets.UTF_8;
    static final Charset MS932 = Charset.forName("windows-31j");  // Windows の「Shift_JIS」。MS932 とも呼ぶ
    static final Charset SJIS = Charset.forName("Shift_JIS");     // 規格どおりの Shift_JIS

    static String hex(byte[] bytes) {
        return HexFormat.ofDelimiter(" ").withUpperCase().formatHex(bytes);
    }

    /** その文字コードにない文字は「なし」にする(getBytes は黙って ? に変える) */
    static String encode(String text, Charset charset) {
        return charset.newEncoder().canEncode(text) ? hex(text.getBytes(charset)) : "なし";
    }

    /** 読めないバイトがあれば、例外にする */
    static String decodeStrictly(byte[] bytes, Charset charset) {
        try {
            return charset.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            return "例外 " + e.getClass().getSimpleName() + ": " + e.getMessage();
        }
    }

    public static void main(String[] args) {
        System.out.println("== 文字 | Unicode の番号 | UTF-8 | MS932 | Shift_JIS");
        for (String c : List.of("A", "あ", "表", "ｱ", "①", "髙", "～", "〜", "𠮷")) {
            System.out.printf("%s | U+%04X | %s | %s | %s%n", c, c.codePointAt(0),
                    encode(c, UTF_8), encode(c, MS932), encode(c, SJIS));
        }

        System.out.println("== 書いた文字コードと違う読み方をする");
        String name = "東京商店";
        byte[] utf8 = name.getBytes(UTF_8);
        byte[] ms932 = name.getBytes(MS932);
        System.out.println("UTF-8 で書き、MS932 で読む: " + new String(utf8, MS932));
        System.out.println("MS932 で書き、UTF-8 で読む: " + new String(ms932, UTF_8));
        System.out.println("UTF-8 で書き、ISO-8859-1 で読む: " + new String(utf8, StandardCharsets.ISO_8859_1).replaceAll("\\p{Cntrl}", "."));

        System.out.println("== 化けた文字を保存し直すと、元に戻せるか");
        String once = new String(utf8, MS932);
        System.out.println("UTF-8 → MS932 で読んだもの: " + new String(once.getBytes(MS932), UTF_8));
        String lost = new String(ms932, UTF_8);
        System.out.println("MS932 → UTF-8 で読んだもの: " + new String(lost.getBytes(UTF_8), MS932));
        System.out.println("保存し直したバイト: " + hex(lost.getBytes(UTF_8)).substring(0, 26) + " …");

        System.out.println("== 入らない文字を書くと、黙って ? になる");
        byte[] written = "髙橋 𠮷田".getBytes(SJIS);
        System.out.println(hex(written) + " = " + new String(written, SJIS));

        System.out.println("== 間違いに気づける読み方");
        System.out.println("MS932 のバイトを UTF-8 で: " + decodeStrictly(ms932, UTF_8));
        System.out.println("UTF-8 のバイトを UTF-8 で: " + decodeStrictly(utf8, UTF_8));
        System.out.println("「" + name + "」の長さ: " + name.length() + " 文字 / UTF-8 " + utf8.length + " バイト / MS932 " + ms932.length + " バイト");
    }
}
