import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/** 受け取ったファイルの文字コード、BOM、改行を調べる。中身は書き換えない */
public class Main {
    static final Charset UTF_8 = StandardCharsets.UTF_8;
    static final Charset MS932 = Charset.forName("windows-31j");

    static Optional<String> decode(byte[] bytes, Charset charset) {
        try {
            return Optional.of(charset.newDecoder().decode(ByteBuffer.wrap(bytes)).toString());
        } catch (CharacterCodingException e) {
            return Optional.empty();
        }
    }

    static String newline(String text) {
        boolean crlf = text.contains("\r\n");
        boolean lf = text.replace("\r\n", "").contains("\n");
        return crlf && lf ? "混在" : crlf ? "CRLF" : lf ? "LF" : "なし";
    }

    static void inspect(Path file) throws IOException {
        byte[] bytes = Files.readAllBytes(file);
        // UTF-8 は決まりが厳しいので、先に試す。MS932 は、違うものでも読めてしまうことがある
        Optional<String> utf8 = decode(bytes, UTF_8);
        Charset charset = utf8.isPresent() ? UTF_8 : MS932;
        String text = utf8.or(() -> decode(bytes, MS932)).orElseThrow();
        boolean bom = text.startsWith("\uFEFF");
        System.out.printf("%s: %s / BOM %s / 改行 %s%n", file.getFileName(), charset, bom ? "あり" : "なし", newline(text));
        System.out.println("  3 行目: " + text.lines().toList().get(2));
        if (text.contains("\uFFFD")) {
            System.out.println("  U+FFFD がある。読み違えたまま保存し直されていて、その文字は元に戻せない");
        }
        if (text.contains("?")) {
            System.out.println("  ? がある。書けない文字が失われた疑い");
        }
        // 化けた行を MS932 のバイトに戻し、UTF-8 として読めるなら、読み違えて保存したもの。U+FFFD のある行は戻せない
        if (charset == UTF_8 && !bom) {
            List<String> lines = text.lines().toList();
            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i);
                if (!MS932.newEncoder().canEncode(line)) {
                    continue;
                }
                Optional<String> original = decode(line.getBytes(MS932), UTF_8);
                if (original.isPresent() && !original.get().equals(line)) {
                    System.out.println("  " + (i + 1) + " 行目は戻せる: " + original.get());
                }
            }
        }
    }

    public static void main(String[] args) throws IOException {
        for (String name : List.of("a.csv", "b.csv", "c.csv", "d.csv", "e.csv")) {
            inspect(Path.of("../data", name));
        }
    }
}
