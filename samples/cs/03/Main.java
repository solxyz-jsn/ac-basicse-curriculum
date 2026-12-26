import java.nio.charset.Charset;
import java.text.Normalizer;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Collectors;

public class Main {
    static final Charset MS932 = Charset.forName("windows-31j");

    static String codePoints(String text) {
        return text.codePoints().mapToObj("U+%04X"::formatted).collect(Collectors.joining(" "));
    }

    static String nfkc(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFKC);
    }

    /** 検索用の形にそろえる。表示や保存には、元の文字を使う */
    static String toSearchKey(String text) {
        return nfkc(text).replaceAll("\\s+", "").toUpperCase(java.util.Locale.ROOT);
    }

    public static void main(String[] args) {
        System.out.println("== 見た目が似ていても、別の文字");
        for (String c : List.of("A", "Ａ", "ア", "ｱ", "ガ", "ｶﾞ", "ー", "－", "-")) {
            System.out.println(c + " = " + codePoints(c) + "(" + c.length() + " 文字)");
        }

        System.out.println("== NFKC でそろえると");
        for (String c : List.of("ＡＢＣ１２３", "ｱｵﾊﾞ商事", "①", "㈱", "㌔", "髙橋", "東京　支店")) {
            System.out.println(c + " → " + nfkc(c));
        }
        System.out.println("検索キー: " + toSearchKey("ｱｵﾊﾞ　ｓhoji") + " / " + toSearchKey("アオバ SHOJI"));

        System.out.println("== 全角の数字を、Java はどう扱うか");
        System.out.println("Integer.parseInt(\"１２３\") = " + Integer.parseInt("１２３"));
        System.out.println("\"１２３\".matches(\"\\\\d+\") = " + "１２３".matches("\\d+"));
        System.out.println("Character.isDigit('１') = " + Character.isDigit('１'));

        System.out.println("== 前後の空白を取る");
        String padded = "　青葉商事　";
        System.out.println("trim: [" + padded.trim() + "] / strip: [" + padded.strip() + "]");

        System.out.println("== 文字数の数え方");
        for (String name : List.of("高橋", "𠮷田", "か\u3099")) {
            System.out.println(name + ": length " + name.length() + " / codePointCount "
                    + name.codePointCount(0, name.length()) + " / " + codePoints(name));
        }
        System.out.println("「𠮷田」を 1 文字で切る: " + codePoints("𠮷田".substring(0, 1)) + "(文字として壊れている)");
        System.out.println("「が」と「か+濁点」は equals: " + "が".equals("か\u3099")
                + " / NFC にそろえると: " + "が".equals(Normalizer.normalize("か\u3099", Normalizer.Form.NFC)));

        System.out.println("== 外字");
        byte[] gaiji = HexFormat.of().parseHex("F040");
        String read = new String(gaiji, MS932);
        System.out.println("MS932 の F0 40 を読む: " + codePoints(read));
        System.out.println("私用領域か: " + (Character.getType(read.codePointAt(0)) == Character.PRIVATE_USE));
    }
}
