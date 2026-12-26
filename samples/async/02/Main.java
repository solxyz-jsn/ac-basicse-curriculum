import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** DB への登録と、キューへの送信。間で落ちたとき、両者が食い違うかを、落ちる場所を変えて調べる */
public class Main {
    static class Crash extends RuntimeException {}

    /** 確定した受注と、キューに届いた知らせ。どちらも、落ちても残る */
    static class World {
        final List<String> orders = new ArrayList<>(), queue = new ArrayList<>(), outbox = new ArrayList<>();
        int steps, crashAt;

        World(int crashAt) { this.crashAt = crashAt; }

        void step(Runnable action) {
            if (++steps == crashAt) throw new Crash();
            action.run();
        }

        String result() {
            boolean order = orders.contains("A1"), message = queue.contains("A1");
            if (order && !message) return "× 受注はあるのに、出荷されない";
            if (!order && message) return "× 受注がないのに、出荷される";
            return order ? "○ 両方ある" + (queue.size() > 1 ? "(知らせは " + queue.size() + " 回)" : "") : "○ 両方ない(利用者がやり直す)";
        }
    }

    // #region ways
    static void dbThenQueue(World w) {
        w.step(() -> w.orders.add("A1"));
        w.step(() -> w.queue.add("A1"));
    }

    static void queueThenDb(World w) {
        w.step(() -> w.queue.add("A1"));
        w.step(() -> w.orders.add("A1"));
    }

    /** 受注と「送る予定」を、同じトランザクションで登録する。送るのは別の処理で、成功するまでくり返す */
    static void outbox(World w) {
        w.step(() -> { w.orders.add("A1"); w.outbox.add("A1"); });   // 1 回の COMMIT
        relay(w);
    }

    static void relay(World w) {
        for (String message : List.copyOf(w.outbox)) {
            w.step(() -> w.queue.add(message));
            w.step(() -> w.outbox.remove(message));   // 送った印
        }
    }
    // #endregion ways

    interface Way { void run(World w); }

    public static void main(String[] args) {
        Map<String, Way> ways = new LinkedHashMap<>();
        ways.put("DB に登録してから、送る", Main::dbThenQueue);
        ways.put("送ってから、DB に登録する", Main::queueThenDb);
        ways.put("送る予定を、DB に一緒に書く", Main::outbox);
        ways.forEach((name, way) -> {
            System.out.println("== " + name);
            for (int crashAt = 1; crashAt <= 3; crashAt++) {
                World w = new World(crashAt);
                try {
                    way.run(w);
                    if (w.steps < crashAt) continue;   // その方法には、そこまで手順がない
                } catch (Crash e) {
                    // 再起動の後。送る予定が残っていれば、続きから送る
                    w.crashAt = -1;
                    relay(w);
                }
                System.out.println("手順 " + crashAt + " の前で落ちた: " + w.result());
            }
        });

        System.out.println("== 途中で断られたら、済んだ手順を取り消す");
        saga(true);
        saga(false);
    }

    // #region saga
    static void saga(boolean creditOk) {
        List<String> undo = new ArrayList<>();
        List<String> log = new ArrayList<>();
        log.add("受付中");
        log.add("在庫を確保");
        undo.addFirst("在庫を戻す");
        if (creditOk) {
            log.add("与信 OK");
            log.add("確定");
        } else {
            log.add("与信 NG");
            log.addAll(undo);          // 逆の順で取り消す
            log.add("お断りを連絡");
        }
        System.out.println(String.join(" → ", log));
    }
    // #endregion saga
}
