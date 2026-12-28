import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/** 直した例。キャッシュのキーを値で比べ、監査ログは 1 本のスレッドがまとめて送る */
public class App {
    static final int REQUESTS = 6000;
    static final int THREADS = 8;

    /** record にすると、値が同じなら同じキーになる */
    record SearchKey(String customer, String month) {}

    record Order(String no, byte[] detail) {}

    static final Map<SearchKey, List<Order>> cache = new ConcurrentHashMap<>();
    static final AtomicInteger done = new AtomicInteger();
    static final BlockingQueue<String> auditQueue = new ArrayBlockingQueue<>(10_000);  // 上限を付ける
    static int auditCount;  // 送るスレッドだけが触る

    public static void main(String[] args) throws InterruptedException {
        System.out.println("PID " + ProcessHandle.current().pid());
        long start = System.nanoTime();
        Thread auditor = Thread.ofPlatform().name("audit").start(App::sendAudit);
        try (var web = Executors.newFixedThreadPool(THREADS)) {
            for (int i = 0; i < REQUESTS; i++) {
                String customer = "C%03d".formatted(i % 50);
                web.execute(() -> handle(customer));
            }
        }
        auditQueue.put(END);
        auditor.join();
        System.out.println("終わった要求: " + done + " 件、監査ログ " + auditCount + " 件");
        System.err.println((System.nanoTime() - start) / 1_000_000 + " ミリ秒");
    }

    static void handle(String customer) {
        List<Order> orders = cache.computeIfAbsent(new SearchKey(customer, "2025-04"), App::search);
        audit(customer + " の受注 " + orders.size() + " 件を照会");
        done.incrementAndGet();
    }

    /** DB の検索のまね。結果は 1 回 20 KB */
    static List<Order> search(SearchKey key) {
        pause(1);
        return List.of(new Order(key.customer + "-1", new byte[10 * 1024]), new Order(key.customer + "-2", new byte[10 * 1024]));
    }

    static final String END = "END";

    /** 列に並べるだけで戻る。列がいっぱいなら、空くまで待つ(監査ログを捨てない) */
    static void audit(String message) {
        try {
            auditQueue.put(java.time.LocalDateTime.now() + " " + message);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** たまっている分を、まとめて送る */
    static void sendAudit() {
        try {
            while (true) {
                List<String> lines = new ArrayList<>();
                lines.add(auditQueue.take());
                auditQueue.drainTo(lines, 500);
                boolean end = lines.remove(END);
                if (!lines.isEmpty()) send(lines);
                auditCount += lines.size();
                if (end) return;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /** 監査ログのサーバーへ送るまね。何行でも 1 回で送る */
    static void send(List<String> lines) { pause(3); }

    static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
