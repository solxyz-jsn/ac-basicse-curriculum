import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** javax のうち、Jakarta EE に移ったものだけを書き換える。使い方: java ToJakarta.java 元 先 */
public class ToJakarta {
    /** 移ったもの(業務システムでよく見るもの)。ここにないものは、人が調べる */
    static final List<String> MOVED = List.of(
            "servlet", "persistence", "validation", "transaction", "inject", "enterprise", "ejb",
            "jms", "mail", "ws.rs", "xml.bind", "xml.ws", "faces", "json", "websocket", "el", "annotation");
    /** 名前は似ているが、Java SE に残ったもの */
    static final List<String> STAYED = List.of("transaction.xa", "annotation.processing");

    static final Pattern NAME = Pattern.compile("\\bjavax\\.([a-z]+(?:\\.[a-z]+)*)");

    static boolean matches(List<String> names, String name) {
        return names.stream().anyMatch(n -> name.equals(n) || name.startsWith(n + "."));
    }

    static String convert(String line) {
        return NAME.matcher(line).replaceAll(m -> {
            boolean moved = matches(MOVED, m.group(1)) && !matches(STAYED, m.group(1));
            return Matcher.quoteReplacement((moved ? "jakarta." : "javax.") + m.group(1));
        });
    }

    public static void main(String[] args) throws IOException {
        List<String> before = Files.readAllLines(Path.of(args[0]));
        List<String> after = before.stream().map(ToJakarta::convert).toList();
        for (int i = 0; i < before.size(); i++) {
            if (!before.get(i).equals(after.get(i))) {
                System.out.println((i + 1) + ": " + after.get(i).strip());
            } else if (before.get(i).contains("javax.")) {
                System.out.println((i + 1) + ": そのまま " + before.get(i).strip());
            }
        }
        Files.write(Path.of(args[1]), after);
    }
}
