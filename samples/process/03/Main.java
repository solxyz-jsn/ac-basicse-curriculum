import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 追跡表(トレーサビリティマトリクス)の抜けを探す。使い方: java Main.java [items.csv] */
public class Main {
    /** 決めたもの(左側)と、それを確かめるテスト(右側)の組 */
    static final Map<String, String> PAIR = new LinkedHashMap<>();
    static {
        PAIR.put("要件", "受入テスト");
        PAIR.put("基本設計", "結合テスト");
        PAIR.put("詳細設計", "単体テスト");
    }

    /** 1 行 = 1 項目。source は、元にした項目の番号 */
    record Item(String id, String kind, String source, String text) {}

    public static void main(String[] args) throws IOException {
        Path file = Path.of(args.length > 0 ? args[0] : "items.csv");
        Map<String, Item> items = new LinkedHashMap<>();
        for (String line : Files.readAllLines(file).stream().skip(1).toList()) {
            String[] c = line.split(",", -1);
            items.put(c[0], new Item(c[0], c[1], c[2], c[3]));
        }

        List<String> problems = new ArrayList<>();
        for (Item item : items.values()) {
            if (!item.kind().equals("要件") && !items.containsKey(item.source())) {
                problems.add(item.id() + " 「" + item.text() + "」の元が分からない(元: "
                        + (item.source().isEmpty() ? "なし" : item.source()) + ")");
            }
            String test = PAIR.get(item.kind());
            if (test != null && find(items, item.id(), test).isEmpty()) {
                problems.add(item.id() + " 「" + item.text() + "」を確かめる" + test + "がない");
            }
        }

        items.values().stream().filter(i -> i.kind().equals("要件")).forEach(requirement -> {
            System.out.println(requirement.id() + " " + requirement.text());
            show(items, requirement.id(), "  ");
        });
        System.out.println(problems.isEmpty() ? "抜けはありません" : "抜け " + problems.size() + " 件");
        problems.forEach(p -> System.out.println("  " + p));
    }

    static List<Item> find(Map<String, Item> items, String source, String kind) {
        return items.values().stream().filter(i -> i.source().equals(source) && i.kind().equals(kind)).toList();
    }

    static void show(Map<String, Item> items, String source, String indent) {
        for (Item item : items.values()) {
            if (item.source().equals(source)) {
                System.out.println(indent + item.id() + " [" + item.kind() + "] " + item.text());
                show(items, item.id(), indent + "  ");
            }
        }
    }
}
