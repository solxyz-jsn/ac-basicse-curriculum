import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** CSV と固定長の、行き違いが起きる所 */
public class Main {
    // #region parse
    /** 「"」で囲まれた中では、カンマも改行も、ただの文字。「""」は「"」1 つ */
    static List<List<String>> parse(String text) {
        var rows = new ArrayList<List<String>>();
        var row = new ArrayList<String>();
        var cell = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (quoted) {
                if (c == '"' && i + 1 < text.length() && text.charAt(i + 1) == '"') { cell.append('"'); i++; }
                else if (c == '"') quoted = false;
                else cell.append(c);
            } else if (c == '"') {
                quoted = true;
            } else if (c == ',') {
                row.add(cell.toString()); cell.setLength(0);
            } else if (c == '\n') {
                row.add(cell.toString()); cell.setLength(0);
                rows.add(row); row = new ArrayList<>();
            } else if (c != '\r') {
                cell.append(c);
            }
        }
        if (quoted) throw new IllegalArgumentException("「\"」が閉じていない");
        return rows;
    }
    // #endregion parse

    // #region write
    static String cell(String s) {
        boolean need = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
        return need ? "\"" + s.replace("\"", "\"\"") + "\"" : s;
    }
    // #endregion write

    // #region encode
    /** 書けない文字があったら、「?」に変えずに止める */
    static byte[] encode(String s, String charset) throws CharacterCodingException {
        ByteBuffer b = Charset.forName(charset).newEncoder()
                .onUnmappableCharacter(CodingErrorAction.REPORT).encode(java.nio.CharBuffer.wrap(s));
        return Arrays.copyOf(b.array(), b.limit());
    }
    // #endregion encode

    // #region fixed
    /** 固定長の 1 項目。入りきらなければ、切らずに止める */
    static String number(long value, int width) {
        String s = String.valueOf(value);
        if (value < 0 || s.length() > width) throw new IllegalArgumentException(value + " は " + width + " 桁に入らない");
        return "0".repeat(width - s.length()) + s;
    }
    // #endregion fixed

    static String show(String s) { return s.replace("\r", "␍").replace("\n", "␊"); }

    public static void main(String[] args) {
        String csv = "コード,名前,備考\r\n"
                + "0012,\"青葉商事, 東京\",\"1 行目\r\n2 行目\"\r\n"
                + "0013,\"\"\"A\"\" ストア\",\r\n";
        System.out.println("# 1 届いた CSV(データは 2 件)");
        System.out.println(csv.replace("\r", ""));
        System.out.println("split で読む: " + csv.split("\r\n").length + " 行、2 行目の列は "
                + csv.split("\r\n")[1].split(",").length + " 個");
        var rows = parse(csv);
        System.out.println("決まりどおりに読む: " + rows.size() + " 行");
        for (var r : rows) System.out.println("  " + r.stream().map(s -> "[" + show(s) + "]").toList());

        System.out.println("# 2 はじめに付く、見えない 3 バイト(BOM)");
        String withBom = "\uFEFFコード,名前";
        String head = withBom.split(",")[0];
        System.out.println("見出しは「" + head.substring(1) + "」に見える。equals(\"コード\") は " + head.equals("コード")
                + "、長さは " + head.length());

        System.out.println("# 3 書けない文字");
        for (String s : List.of("高橋", "髙橋", "①", "〜")) {
            var line = new StringBuilder(s);
            for (String cs : List.of("Shift_JIS", "windows-31j")) {
                try {
                    int length = encode(s, cs).length;
                    line.append("  ").append(cs).append(": ").append(length).append(" バイト");
                } catch (CharacterCodingException e) {
                    line.append("  ").append(cs).append(": 書けない");
                }
            }
            System.out.println(line);
        }
        System.out.println("getBytes だと、止まらずに: "
                + new String("髙橋".getBytes(Charset.forName("Shift_JIS")), Charset.forName("Shift_JIS")));

        System.out.println("# 4 桁あふれ(金額は 7 桁)");
        System.out.println(number(120_000, 7));
        long big = 12_345_678;
        String s = String.valueOf(big);
        System.out.println("後ろを切ると " + s.substring(0, 7) + "、前を切ると " + s.substring(1));
        try {
            number(big, 7);
        } catch (IllegalArgumentException e) {
            System.out.println("止める: " + e.getMessage());
        }
        System.out.println("# 5 書き出す");
        System.out.println(cell("青葉商事, 東京") + "," + cell("\"A\" ストア") + "," + cell("ふつう"));
        System.out.println("UTF-8 で " + "髙橋".getBytes(StandardCharsets.UTF_8).length + " バイト");
    }
}
