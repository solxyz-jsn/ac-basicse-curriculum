import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    static final int REQUESTS = 100;

    public static void main(String[] args) {
        // 100 件の在庫照会。1 件ごとに、外部 API の返事を 0.1 秒待つ
        run("スレッド 10 本のプール", Executors.newFixedThreadPool(10), Main::callApi);
        run("仮想スレッド", Executors.newVirtualThreadPerTaskExecutor(), Main::callApi);

        // 相手が同時に 10 件しか受けられないなら、Semaphore で数を絞る
        Semaphore permits = new Semaphore(10);
        run("仮想スレッド + 同時 10 件まで", Executors.newVirtualThreadPerTaskExecutor(), () -> {
            permits.acquireUninterruptibly();
            try {
                callApi();
            } finally {
                permits.release();
            }
        });
    }

    static final AtomicInteger running = new AtomicInteger();
    static final AtomicInteger peak = new AtomicInteger();

    /** 外部 API の呼び出しのまね。同時に何件が待っているかを数える */
    static void callApi() {
        peak.accumulateAndGet(running.incrementAndGet(), Math::max);
        try {
            Thread.sleep(Duration.ofMillis(100));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            running.decrementAndGet();
        }
    }

    static void run(String name, ExecutorService executor, Runnable task) {
        peak.set(0);
        Instant start = Instant.now();
        try (executor) {  // close() は、渡した仕事がすべて終わるまで待つ
            for (int i = 0; i < REQUESTS; i++) {
                executor.submit(task);
            }
        }
        System.out.println(name + ": 同時に最大 " + peak.get() + " 件");
        // かかった時間は毎回変わるので、標準エラー出力に分ける
        System.err.println("  " + Duration.between(start, Instant.now()).toMillis() + " ミリ秒");
    }
}
