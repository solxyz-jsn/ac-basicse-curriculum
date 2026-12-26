import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public class Main {
    // #region decision
    /** 送料: 1 万円以上なら無料。離島は、無料のときも 1,200 円を足す */
    static int shippingFee(int itemsTotal, boolean remote) {
        int base = itemsTotal >= 10_000 ? 0 : 800;
        return base + (remote ? 1_200 : 0);
    }

    static void decisionTable() {
        System.out.println("1 万円以上 | 離島   | 送料");
        for (boolean free : new boolean[] {true, false}) {
            for (boolean remote : new boolean[] {true, false}) {
                System.out.printf("%s     | %s | %,d 円%n", free ? "はい  " : "いいえ", remote ? "はい  " : "いいえ",
                        shippingFee(free ? 10_000 : 9_999, remote));
            }
        }
    }
    // #endregion decision

    // #region state
    enum Status { 受付, 出荷済, 完了, 取消 }

    enum Event { 出荷する, 受け取る, 取り消す }

    /** 書かれていない組み合わせは、できない操作 */
    static final Map<Status, Map<Event, Status>> NEXT = Map.of(
            Status.受付, Map.of(Event.出荷する, Status.出荷済, Event.取り消す, Status.取消),
            Status.出荷済, Map.of(Event.受け取る, Status.完了),
            Status.完了, Map.of(),
            Status.取消, Map.of());

    static void stateTable() {
        Set<Event> events = EnumSet.allOf(Event.class);
        System.out.println("今の状態 | " + String.join(" | ", events.stream().map(Event::name).toList()));
        for (Status status : Status.values()) {
            System.out.println(status + " | " + String.join(" | ", events.stream()
                    .map(e -> NEXT.get(status).containsKey(e) ? "→ " + NEXT.get(status).get(e) : "できない").toList()));
        }
    }
    // #endregion state

    public static void main(String[] args) {
        System.out.println("== デシジョンテーブル");
        decisionTable();
        System.out.println("== 状態遷移表");
        stateTable();
    }
}
