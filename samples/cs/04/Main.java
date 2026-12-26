import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HexFormat;

public class Main {
    static final String BOM = "\uFEFF";

    /** 改行と BOM が見えるようにする */
    static String visible(String text) {
        return text.replace(BOM, "[BOM]").replace("\r", "[CR]").replace("\n", "[LF]");
    }

    static String hex(byte[] bytes) {
        return HexFormat.ofDelimiter(" ").withUpperCase().formatHex(bytes);
    }

    static String withoutBom(String text) {
        return text.startsWith(BOM) ? text.substring(1) : text;
    }

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("orders", ".csv");
        try {
            // Excel の「CSV UTF-8(コンマ区切り)」と同じ形: 先頭に BOM、改行は CRLF
            Files.writeString(file, BOM + "code,qty\r\nP001,10\r\n");
            String text = Files.readString(file);

            System.out.println("== ファイルの中身");
            System.out.println(hex(Files.readAllBytes(file)));
            System.out.println(visible(text));

            System.out.println("== \\n だけで区切る");
            String[] lines = text.split("\n");
            System.out.println("1 行目: " + visible(lines[0]));
            System.out.println("数量: " + visible(lines[1].split(",")[1]));
            try {
                Integer.parseInt(lines[1].split(",")[1]);
            } catch (NumberFormatException e) {
                System.out.println("数値にする: " + visible(e.getMessage()));
            }
            System.out.println("1 列目の名前は code か: " + lines[0].split(",")[0].equals("code"));

            System.out.println("== 改行と BOM を考えて読む");
            var good = withoutBom(text).lines().toList();
            System.out.println("1 行目: " + visible(good.get(0)));
            System.out.println("数量: " + Integer.parseInt(good.get(1).split(",")[1]));
            System.out.println("1 列目の名前は code か: " + good.get(0).split(",")[0].equals("code"));

            System.out.println("== BOM のバイト(UTF-8)");
            System.out.println(hex(BOM.getBytes(StandardCharsets.UTF_8)));
        } finally {
            Files.delete(file);
        }
    }
}
