import java.util.List;
import java.util.Map;

/** 返品の処理。変わる理由ごとに分けた例 */
public class Main {
    /** 変えられない。返金額を、元の値段に上書きしない */
    record Return(String no, String type, int price, int days) {}

    enum Way { MONEY, POINT }
    record Refund(Way way, int amount) {}

    /** 返金の決まり。種類が増えたら、1 行足す */
    interface Rule { Refund of(Return r); }

    static final Map<String, Rule> RULES = Map.of(
            "通常", r -> new Refund(Way.MONEY, r.days() > 30 ? 0 : r.price()),
            "不良品", r -> new Refund(Way.MONEY, r.price()),
            "セール", r -> new Refund(Way.MONEY, r.price() / 2),
            "福袋", r -> new Refund(Way.POINT, r.price()));

    static Refund decide(Return r) {
        Rule rule = RULES.get(r.type());
        if (rule == null) throw new IllegalArgumentException("決まりのない種類: " + r.type());
        return rule.of(r);
    }

    static class PayException extends RuntimeException {
        PayException(String message) { super(message); }
    }

    /** 返金する相手。本番は銀行、試すときは偽物を渡す */
    interface Payer { void pay(String no, Refund refund); }

    static class ReturnService {
        private final Payer payer;
        ReturnService(Payer payer) { this.payer = payer; }

        /** 1 件の失敗で、ほかの返品を止めない。だから、1 件ごとの境目で捕まえる */
        void process(List<Return> list) {
            int total = 0, failed = 0;
            for (Return r : list) {
                try {
                    Refund f = decide(r);
                    payer.pay(r.no(), f);
                    if (f.way() == Way.MONEY) total += f.amount();
                    log("INFO", "返金した return=" + r.no() + " way=" + f.way() + " amount=" + f.amount());
                } catch (RuntimeException e) {
                    failed++;
                    log("ERROR", "返金できない return=" + r.no() + " type=" + r.type() + " 理由=" + e.getMessage());
                }
            }
            System.out.println("合計 " + total + " 円、失敗 " + failed + " 件");
        }
    }

    /** 1 ファイルで動かすための代わり。本物では SLF4J を使い、例外そのものも渡す */
    static void log(String level, String message) { System.out.println(level + " " + message); }

    public static void main(String[] args) {
        Payer fake = (no, refund) -> {
            if (no.equals("R3")) throw new PayException("口座がありません");
        };
        new ReturnService(fake).process(List.of(
                new Return("R1", "通常", 3000, 10),
                new Return("R2", "通常", 5000, 40),
                new Return("R3", "不良品", 8000, 5),
                new Return("R4", "セール", 2000, 3),
                new Return("R5", "福袋", 10000, 2),
                new Return("R6", "予約", 4000, 1)));
    }
}
