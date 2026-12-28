import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/** 受注照会のアプリのまね。本番で「だんだん遅くなり、昼過ぎに落ちる」と報告されている */
public class App {
    static final int REQUESTS = 6000;
    static final int THREADS = 8;

    static class SearchKey {
        private final String customer;
        private final String month;

        SearchKey(String customer, String month) {
            this.customer = customer;
            this.month = month;
        }
    }

    record Order(String no, byte[] detail) {}

    static final Map<SearchKey, List<Order>> cache = new ConcurrentHashMap<>();
    static final AtomicInteger done = new AtomicInteger();
    static final Object auditLock = new Object();
    static int auditCount;

    public static void main(String[] args) {
        System.out.println("PID " + ProcessHandle.current().pid());
        long start = System.nanoTime();
        try (var web = Executors.newFixedThreadPool(THREADS)) {
            for (int i = 0; i < REQUESTS; i++) {
                String customer = "C%03d".formatted(i % 50);
                web.execute(() -> handle(customer));
            }
        }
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

    /** 監査ログ。順番を守るために鍵をかけている */
    static void audit(String message) {
        synchronized (auditLock) {
            String line = java.time.LocalDateTime.now() + " " + message;
            send(line);
            auditCount++;
        }
    }

    /** 監査ログのサーバーへ送るまね */
    static void send(String line) { pause(3); }

    static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
