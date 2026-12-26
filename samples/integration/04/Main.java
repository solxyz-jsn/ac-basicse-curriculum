import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** メッセージキューの動きをまねる。本物の製品ではなく、「少なくとも 1 回は届く」という約束だけを見る */
public class Main {
    record Message(String id, String body, int tries) {}

    // #region broker
    /** 渡したものは、「済んだ」と言われるまで消さない */
    static class Queue {
        final ArrayDeque<Message> waiting = new ArrayDeque<>();
        final List<Message> dead = new ArrayList<>();
        static final int MAX = 3;

        void send(String id, String body) { waiting.addLast(new Message(id, body, 1)); }

        /** 受け取った人が例外を投げたら、済んでいないと見なし、もう一度渡す。3 回だめなら、別の箱へ */
        void deliver(Consumer consumer) {
            while (!waiting.isEmpty()) {
                Message m = waiting.pollFirst();
                try {
                    consumer.receive(m);
                } catch (RuntimeException e) {
                    System.out.println("  " + m.id() + " " + m.tries() + " 回目: " + e.getMessage());
                    if (m.tries() == MAX) dead.add(m);
                    else waiting.addLast(new Message(m.id(), m.body(), m.tries() + 1));
                }
            }
        }
    }

    interface Consumer { void receive(Message m); }
    // #endregion broker

    // #region consumer
    static class Stock {
        int quantity = 100;
        final Set<String> done = new HashSet<>();     // 本物では、在庫と同じ DB の表に置く
        boolean crashOnce = true;

        /** 在庫は減らしたが、「済んだ」と言う前に落ちる(m2 の 1 回目だけ) */
        void bad(Message m) {
            quantity -= Integer.parseInt(m.body());
            crash(m);
        }

        /** 済んだ番号を覚えておき、2 回目は何もしない。在庫と番号は、同じトランザクションで確定する */
        void good(Message m) {
            if (done.contains(m.id())) {
                System.out.println("  " + m.id() + " はもう済んでいる");
                return;
            }
            quantity -= Integer.parseInt(m.body());
            done.add(m.id());
            crash(m);
        }

        void crash(Message m) {
            if (m.id().equals("m2") && crashOnce) {
                crashOnce = false;
                throw new IllegalStateException("「済んだ」と伝える前に落ちた");
            }
        }
    }
    // #endregion consumer

    static Queue orders() {
        var q = new Queue();
        q.send("m1", "10");
        q.send("m2", "20");
        q.send("m3", "30");
        return q;
    }

    public static void main(String[] args) {
        System.out.println("# 1 出荷 10、20、30 個。在庫は 100 個なので、40 個残るはず");
        var bad = new Stock();
        orders().deliver(bad::bad);
        System.out.println("そのまま減らす: 残り " + bad.quantity + " 個");

        var good = new Stock();
        orders().deliver(good::good);
        System.out.println("番号を覚える:   残り " + good.quantity + " 個");

        System.out.println("# 2 どうしても処理できないもの");
        var q = new Queue();
        q.send("m4", "5");
        q.send("m5", "五個");
        q.send("m6", "5");
        var s = new Stock();
        q.deliver(s::good);
        System.out.println("残り " + s.quantity + " 個。別の箱: " + q.dead.stream().map(Message::id).toList());

        System.out.println("# 3 順番。1 回失敗したものは、後ろに回る");
        var seen = new ArrayList<String>();
        var once = new HashSet<String>();
        var q3 = new Queue();
        q3.send("登録", "");
        q3.send("変更", "");
        q3.send("取消", "");
        q3.deliver(m -> {
            if (m.id().equals("登録") && once.add("x")) throw new IllegalStateException("DB が混んでいる");
            seen.add(m.id());
        });
        System.out.println("処理した順: " + String.join(" → ", seen));
    }
}
