import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    static final int REQUESTS = 100;
    static final int CONNECTIONS = 10;

    /** DB の接続プールのまね。10 本あり、0.7 秒待っても空かなければ失敗する */
    static class ConnectionPool {
        private final Semaphore connections = new Semaphore(CONNECTIONS, true);

        void use(Runnable work) {
            try {
                if (!connections.tryAcquire(700, TimeUnit.MILLISECONDS)) {
                    throw new IllegalStateException("接続が取れない(時間切れ)");
                }
            } catch (InterruptedException e) {
                throw new IllegalStateException(e);
            }
            try {
                work.run();
            } finally {
                connections.release();
            }
        }
    }

    public static void main(String[] args) {
        run("A. 接続を持ったまま、外部 API を待つ", pool ->
                pool.use(() -> {
                    query();
                    callApi();
                }));
        run("B. 接続を返してから、外部 API を待つ", pool -> {
            pool.use(Main::query);
            callApi();
        });

        System.out.println("ThreadLocal に入れた、作るのが重い部品の数");
        System.out.println("  スレッド 10 本のプール: " + countParts(Executors.newFixedThreadPool(10)) + " 個");
        System.out.println("  仮想スレッド: " + countParts(Executors.newVirtualThreadPerTaskExecutor()) + " 個");
    }

    static void query() { pause(5); }

    static void callApi() { pause(195); }

    interface Request { void handle(ConnectionPool pool); }

    static void run(String name, Request request) {
        ConnectionPool pool = new ConnectionPool();
        AtomicInteger ok = new AtomicInteger();
        AtomicInteger timeout = new AtomicInteger();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < REQUESTS; i++) {
                executor.submit(() -> {
                    try {
                        request.handle(pool);
                        ok.incrementAndGet();
                    } catch (IllegalStateException e) {
                        timeout.incrementAndGet();
                    }
                });
            }
        }
        System.out.println(name + ": 成功 " + ok + " 件 / 時間切れ " + timeout + " 件");
    }

    static int countParts(ExecutorService executor) {
        AtomicInteger created = new AtomicInteger();
        ThreadLocal<Integer> part = ThreadLocal.withInitial(created::incrementAndGet);
        try (executor) {
            for (int i = 0; i < REQUESTS; i++) {
                executor.submit(() -> {
                    part.get();
                    pause(5);
                });
            }
        }
        return created.get();
    }

    static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
