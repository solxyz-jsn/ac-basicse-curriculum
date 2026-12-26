import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/** IF 設計書の表のとおりに、固定長のファイルを書いて、読む */
public class Main {
    record Field(String name, int start, int length) {
    }

    public static void main(String[] args) throws Exception {
        List<Field> layout = Files.readAllLines(Path.of("layout.csv")).stream().skip(1)
                .map(line -> line.split(",")).map(c -> new Field(c[0], Integer.parseInt(c[1]), Integer.parseInt(c[2]))).toList();
        // #region layout
        int expected = 1;
        for (Field f : layout) {
            if (f.start() != expected) {
                System.out.println("すき間か重なり: " + f.name() + " は " + expected + " から始まるはず");
            }
            expected = f.start() + f.length();
        }
        System.out.println("1 件の長さ: " + (expected - 1) + " バイト");
        // #endregion layout

        Charset sjis = Charset.forName("Windows-31J");
        byte[] record = write(layout, List.of("C0001", "青葉商事", "20261208", "000012000"), sjis);
        System.out.println("# 決めたとおり(Shift_JIS)に書いて、読む");
        read(layout, record, sjis);

        byte[] wrong = write(layout, List.of("C0001", "青葉商事", "20261208", "000012000"), StandardCharsets.UTF_8);
        System.out.println("# 相手が UTF-8 で書いてきた。長さは " + wrong.length + " バイト");
        read(layout, wrong, sjis);

        System.out.println("# 相手が「20 文字」と読んで書いてきた");
        byte[] chars = ("C0001" + "青葉商事" + " ".repeat(16) + "20261208" + "000012000").getBytes(sjis);
        System.out.println("長さは " + chars.length + " バイト");
        read(layout, chars, sjis);
    }

    static byte[] write(List<Field> layout, List<String> values, Charset charset) {
        ByteBuffer out = ByteBuffer.allocate(layout.stream().mapToInt(Field::length).sum());
        for (int i = 0; i < layout.size(); i++) {
            byte[] field = new byte[layout.get(i).length()];
            Arrays.fill(field, (byte) ' ');
            byte[] value = values.get(i).getBytes(charset);
            System.arraycopy(value, 0, field, 0, value.length);
            out.put(field);
        }
        return out.array();
    }

    static void read(List<Field> layout, byte[] record, Charset charset) {
        for (Field f : layout) {
            byte[] part = Arrays.copyOfRange(record, f.start() - 1, f.start() - 1 + f.length());
            System.out.println(f.name() + " [" + new String(part, charset).strip() + "]");
        }
    }
}
