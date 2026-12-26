import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/** 出荷案内の作成。書き換えの例。出力は書き換える前と同じ */
public class Main {
    static final String LINES = """
            S001,若松工業,tanaka@example.com,T,P01,3
            S002,青葉商事,,T,P02,1
            s001,若松工業,tanaka@example.com,T,P01,3
            S003,港運輸,ito@example.com,Y,P03,2
            S004,若松工業,tanaka@example.com,M,P02,5
            S005,青葉商事,,X,P01,4
            """;

    public static void main(String[] args) {
        var shipments = load(LINES.lines().toList());
        System.out.println("出荷 " + shipments.size() + " 件");

        quantityByCustomer(shipments).forEach((customer, quantity) ->
                System.out.println(customer + ": " + quantity));

        var targets = mailTargets(shipments);
        targets.add("shipping@example.com");
        System.out.println(targets);

        for (var s : shipments) {
            System.out.println("----");
            System.out.println(notice(s));
        }
    }

    /** 出荷番号の大文字と小文字だけが違う行は、重複として除く */
    static List<Shipment> load(List<String> lines) {
        var seen = new HashSet<String>();
        return lines.stream()
                .map(Shipment::parse)
                .filter(s -> seen.add(s.id().toUpperCase(Locale.ROOT)))
                .toList();
    }

    /** LinkedHashMap を指定し、最初に出てきた順を保つ */
    static Map<String, Integer> quantityByCustomer(List<Shipment> shipments) {
        return shipments.stream().collect(Collectors.groupingBy(
                Shipment::customer, LinkedHashMap::new, Collectors.summingInt(Shipment::quantity)));
    }

    /** 呼び出し側が追加するので、変更できるリストで返す */
    static List<String> mailTargets(List<Shipment> shipments) {
        return shipments.stream()
                .map(Shipment::mail)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toCollection(ArrayList::new));
    }

    static String carrierName(String code) {
        return switch (code) {
            case "T" -> "トラック便";
            case "Y", "M" -> "宅配便";
            default -> "未定";
        };
    }

    static String notice(Shipment s) {
        return """
                宛先: %s
                %s 御中

                  出荷番号: %s
                  商品: %s × %d
                  配送: %s""".formatted(
                Optional.ofNullable(s.mail()).orElse("(電話で連絡)"),
                s.customer(), s.id(), s.product(), s.quantity(), carrierName(s.carrier()));
    }
}

/** 重複の判定は load で行うので、equals は record の標準のまま使う */
record Shipment(String id, String customer, String mail, String carrier, String product, int quantity) {
    static Shipment parse(String line) {
        var c = line.split(",");
        return new Shipment(c[0], c[1], c[2].isEmpty() ? null : c[2], c[3], c[4], Integer.parseInt(c[5]));
    }
}
